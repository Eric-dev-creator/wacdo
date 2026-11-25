package wacdo;

import java.util.Map;
import java.net.URI;
import java.net.http.*;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import wacdo.entity.Collaborateur;
import wacdo.repository.CollaborateurRepository;
import wacdo.service.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SecuriteIntegrationTests {
    @LocalServerPort int port;
    @Autowired CollaborateurRepository repository;
    @Autowired PasswordEncoder encoder;
    @Autowired CompteService comptes;
    @Autowired CollaborateurService collaborateurs;
    @BeforeEach void preparer() { ConnexionTest.preparer(repository, encoder); }
    Collaborateur nouveau() {
        return collaborateurs.creer("Nom", "Test", "compte-" + System.nanoTime() + "@example.test", LocalDate.of(2026,1,1));
    }

    @Test void anonymeEtConnexionInvalide() throws Exception {
        var client = ConnexionTest.client();
        for (String route : new String[]{"/restaurants", "/collaborateurs", "/fonctions", "/affectations", "/comptes/1"}) {
            var reponse = ConnexionTest.get(client, port, route);
            assertEquals(302, reponse.statusCode());
            assertTrue(reponse.headers().firstValue("Location").orElseThrow().endsWith("/login"));
        }
        var reponse = ConnexionTest.post(client, port, "/login", Map.of("username", ConnexionTest.EMAIL, "password", "incorrect"), "/login");
        assertTrue(reponse.headers().firstValue("Location").orElseThrow().endsWith("/login?error"));
        assertTrue(ConnexionTest.get(client, port, "/login?error").body().contains("compte non autorisé"));
    }
    @Test void administrateurConnecteEtDeconnexionAvecCsrf() throws Exception {
        var client = ConnexionTest.client(); ConnexionTest.connecter(client, port);
        assertEquals(200, ConnexionTest.get(client, port, "/restaurants").statusCode());
        var sansCsrf = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/logout"))
            .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(403, sansCsrf.statusCode());
        assertEquals(302, ConnexionTest.post(client, port, "/logout", Map.of(), "/restaurants").statusCode());
        assertEquals(302, ConnexionTest.get(client, port, "/restaurants").statusCode());
    }
    @Test void gestionDuCompteHashEtRevocationImmediate() throws Exception {
        var collaborateur = nouveau();
        var client = ConnexionTest.client(); ConnexionTest.connecter(client, port);
        String route = "/comptes/" + collaborateur.getId();
        var tropCourt = ConnexionTest.post(client, port, route, Map.of("administrateur", "true", "motDePasse", "court"), route);
        assertEquals(200, tropCourt.statusCode()); assertTrue(tropCourt.body().contains("12 caractères"));
        assertFalse(repository.findById(collaborateur.getId()).orElseThrow().isAdministrateur());
        var valide = ConnexionTest.post(client, port, route, Map.of("administrateur", "true", "motDePasse", "SecretDeTest-2026"), route);
        assertEquals(302, valide.statusCode());
        var compte = repository.findById(collaborateur.getId()).orElseThrow();
        assertTrue(encoder.matches("SecretDeTest-2026", compte.getMotDePasse()));
        assertNotEquals("SecretDeTest-2026", compte.getMotDePasse());
        assertFalse(ConnexionTest.get(client, port, route).body().contains(compte.getMotDePasse()));
        var second = ConnexionTest.client();
        assertEquals(302, ConnexionTest.post(second, port, "/login", Map.of("username",compte.getEmail(),"password","SecretDeTest-2026"),"/login").statusCode());
        assertEquals(200, ConnexionTest.get(second, port, "/restaurants").statusCode());
        assertEquals(302, ConnexionTest.post(client, port, route, Map.of(), route).statusCode());
        assertEquals(403, ConnexionTest.get(second, port, "/restaurants").statusCode());
        assertNull(repository.findById(compte.getId()).orElseThrow().getMotDePasse());
    }
    @Test void nonAdministrateurRefuseEtCompteCourantProtege() throws Exception {
        var compte = nouveau();
        compte.setMotDePasse(encoder.encode("SecretDeTest-2026")); repository.saveAndFlush(compte);
        var client = ConnexionTest.client();
        var reponse = ConnexionTest.post(client, port, "/login", Map.of("username",compte.getEmail(),"password","SecretDeTest-2026"),"/login");
        assertTrue(reponse.headers().firstValue("Location").orElseThrow().endsWith("/login?error"));
        var admin = repository.findByEmailIgnoreCase(ConnexionTest.EMAIL).getFirst();
        assertThrows(OperationRefuseeException.class, () -> comptes.configurer(admin.getId(),false,"",ConnexionTest.EMAIL));
        assertThrows(OperationRefuseeException.class, () -> collaborateurs.supprimer(admin.getId()));
        assertThrows(OperationRefuseeException.class, () -> collaborateurs.creer("Autre","Test",ConnexionTest.EMAIL.toUpperCase(),LocalDate.now()));
    }
}
