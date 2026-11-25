package wacdo;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import wacdo.repository.RestaurantRepository;

import static org.junit.jupiter.api.Assertions.*;

// Application réelle et base H2 isolée : Aiven n'est jamais contacté.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RestaurantIntegrationTests {
    private final HttpClient client = ConnexionTest.client();
    @LocalServerPort int port;
    @Autowired wacdo.repository.CollaborateurRepository comptesTest;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encoderTest;
    @org.junit.jupiter.api.BeforeEach
    void connexionAvantTest() throws Exception {
        ConnexionTest.preparer(comptesTest, encoderTest);
        ConnexionTest.connecter(client, port);
    }

    @Autowired RestaurantRepository repository;

    @Test void leFormulaireValideEnregistreEtLeFormulaireInvalideConserveLaSaisie() throws Exception {
        // Le client est connecté avant chaque test.
        URI uri = URI.create("http://127.0.0.1:" + port + "/restaurants");
        var page = client.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, page.statusCode());
        var token = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(page.body());
        assertTrue(token.find(), "Le formulaire doit contenir un jeton CSRF.");
        String csrf = URLEncoder.encode(token.group(1), StandardCharsets.UTF_8);
        long avant = repository.count();

        var sansJeton = client.send(HttpRequest.newBuilder(uri)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString("nom=Test")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(403, sansJeton.statusCode());

        String champs = "&adresse=1+rue+Exemple&codePostal=06000&ville=Nice";
        var invalide = client.send(HttpRequest.newBuilder(uri)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + csrf + "&nom=+++" + champs)).build(),
            HttpResponse.BodyHandlers.ofString());
        assertEquals(200, invalide.statusCode());
        assertTrue(invalide.body().contains("Le nom du restaurant est obligatoire."));
        assertTrue(invalide.body().contains("value=\"06000\""));
        assertEquals(avant, repository.count());

        String nom = "Restaurant test " + System.nanoTime();
        var valide = client.send(HttpRequest.newBuilder(uri)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + csrf + "&nom="
                + URLEncoder.encode(nom, StandardCharsets.UTF_8) + champs)).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(302, valide.statusCode());
        assertTrue(valide.headers().firstValue("Location").orElseThrow().endsWith("/restaurants"));
        assertEquals(avant + 1, repository.count());
        var enregistre = repository.findAll().stream().filter(r -> nom.equals(r.getNom())).findFirst().orElseThrow();
        assertEquals("06000", enregistre.getCodePostal());

        var liste = client.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString());
        assertTrue(liste.body().contains(nom));
        assertTrue(liste.body().contains("Le restaurant a été enregistré."));
        assertEquals(avant + 1, repository.count(), "Relire la liste ne doit pas répéter l'ajout.");
    }
}
