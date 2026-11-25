package wacdo;

import java.net.URI;
import java.net.CookieManager;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import wacdo.entity.Fonction;
import wacdo.repository.FonctionRepository;
import static org.junit.jupiter.api.Assertions.*;
import static wacdo.validation.ReglesFonction.INTITULE_MAX;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FonctionIntegrationTests {
    private final HttpClient client = ConnexionTest.client();
    @LocalServerPort int port;
    @Autowired wacdo.repository.CollaborateurRepository comptesTest;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encoderTest;
    @org.junit.jupiter.api.BeforeEach
    void connexionAvantTest() throws Exception {
        ConnexionTest.preparer(comptesTest, encoderTest);
        ConnexionTest.connecter(client, port);
    }

    @Autowired FonctionRepository repository;
    @Autowired Validator validator;

    @Test void sauvegardeEtAffichageDepuisLaBaseDeTest() throws Exception {
        Fonction fonction = new Fonction();
        fonction.setIntitule("Poste test " + System.nanoTime());
        repository.saveAndFlush(fonction);
        try {
            assertEquals(fonction.getIntitule(), repository.findById(fonction.getId()).orElseThrow().getIntitule());
            var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/fonctions"))
                .build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
            assertTrue(response.body().contains(fonction.getIntitule()));
            assertTrue(response.body().contains("name=\"_csrf\""));
        } finally { repository.deleteById(fonction.getId()); }
    }

    @Test void refuseUnIntituleVideOuTropLong() {
        Fonction fonction = new Fonction();
        fonction.setIntitule("   ");
        assertFalse(validator.validate(fonction).isEmpty());
        fonction.setIntitule("a".repeat(INTITULE_MAX + 1));
        assertFalse(validator.validate(fonction).isEmpty());
    }

    @Test void accesAnonymeRedirigeVersConnexion() throws Exception {
        var response = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/fonctions")).build(),
            HttpResponse.BodyHandlers.ofString());
        assertEquals(302, response.statusCode());
        assertTrue(response.headers().firstValue("Location").orElseThrow().endsWith("/login"));
    }

    @Test void formulaireEnregistreEtRefuseUnIntituleVide() throws Exception {
        // Le client est connecté avant chaque test.
        URI uri = URI.create("http://127.0.0.1:" + port + "/fonctions");
        var page = client.send(HttpRequest.newBuilder(uri).build(),
            HttpResponse.BodyHandlers.ofString());
        var matcher = java.util.regex.Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(page.body());
        assertTrue(matcher.find());
        String token = URLEncoder.encode(matcher.group(1), StandardCharsets.UTF_8);
        String titre = "Formulaire test " + System.nanoTime();
        long avant = repository.count();
        try {
            var request = HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + token + "&intitule=" + URLEncoder.encode(titre, StandardCharsets.UTF_8))).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(302, response.statusCode());
            assertEquals(avant + 1, repository.count());
            var vide = HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + token + "&intitule=+++" )).build();
            var erreur = client.send(vide, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, erreur.statusCode());
            assertTrue(erreur.body().contains("obligatoire"));
            assertEquals(avant + 1, repository.count());
        } finally {
            repository.findAll().stream().filter(f -> titre.equals(f.getIntitule())).forEach(repository::delete);
        }
    }
}
