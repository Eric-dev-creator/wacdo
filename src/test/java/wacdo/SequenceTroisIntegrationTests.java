package wacdo;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import wacdo.repository.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SequenceTroisIntegrationTests {
    @LocalServerPort int port;
    @Autowired wacdo.repository.CollaborateurRepository comptesTest;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encoderTest;
    @org.junit.jupiter.api.BeforeEach
    void connexionAvantTest() throws Exception {
        ConnexionTest.preparer(comptesTest, encoderTest);
        ConnexionTest.connecter(client, port);
    }

    @Autowired RestaurantRepository restaurants;
    @Autowired FonctionRepository fonctions;
    @Autowired CollaborateurRepository collaborateurs;
    @Autowired AffectationRepository affectations;
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

    private HttpResponse<String> get(String chemin) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + chemin)).build(),
            HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String chemin, Map<String, String> champs) throws Exception {
        String liste = "/" + chemin.split("/")[1];
        var page = get(liste);
        assertEquals(200, page.statusCode(), page.body());
        var token = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(page.body());
        assertTrue(token.find(), "Jeton CSRF manquant pour " + liste);
        var valeurs = new LinkedHashMap<>(champs);
        valeurs.put("_csrf", token.group(1));
        String corps = valeurs.entrySet().stream().map(e -> encoder(e.getKey()) + "=" + encoder(e.getValue()))
            .collect(Collectors.joining("&"));
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + chemin))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(corps)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String encoder(String valeur) { return URLEncoder.encode(valeur, StandardCharsets.UTF_8); }
    private void succes(String chemin, Map<String, String> champs) throws Exception {
        var reponse = post(chemin, champs);
        assertEquals(302, reponse.statusCode(), reponse.body());
    }

    @Test void crudCompletEtRelationsProtegentLesDonnees() throws Exception {
        String suffixe = String.valueOf(System.nanoTime());
        succes("/restaurants", Map.of("nom", "Restaurant " + suffixe, "adresse", "1 rue Exemple", "codePostal", "06000", "ville", "Nice"));
        succes("/fonctions", Map.of("intitule", "Poste " + suffixe));
        succes("/collaborateurs", Map.of("nom", "Nom " + suffixe, "prenom", "Alex", "email", "alex@example.test", "datePremiereEmbauche", "2026-01-01"));
        Long restaurantId = restaurants.findAll().stream().filter(r -> r.getNom().equals("Restaurant " + suffixe)).findFirst().orElseThrow().getId();
        Long fonctionId = fonctions.findAll().stream().filter(f -> f.getIntitule().equals("Poste " + suffixe)).findFirst().orElseThrow().getId();
        Long collaborateurId = collaborateurs.findAll().stream().filter(c -> c.getNom().equals("Nom " + suffixe)).findFirst().orElseThrow().getId();
        var champsAffectation = new LinkedHashMap<>(Map.of("collaborateurId", collaborateurId.toString(),
            "restaurantId", restaurantId.toString(), "fonctionId", fonctionId.toString(), "debut", "2026-02-01", "fin", ""));
        succes("/affectations", champsAffectation);
        var affectation = affectations.findAll().stream().filter(a -> a.getCollaborateur().getId().equals(collaborateurId)).findFirst().orElseThrow();
        Long affectationId = affectation.getId();
        assertEquals(restaurantId, affectation.getRestaurant().getId());
        assertEquals(fonctionId, affectation.getFonction().getId());
        assertNull(affectation.getFin());

        for (String chemin : new String[]{"/restaurants/" + restaurantId + "/modifier", "/fonctions/" + fonctionId + "/modifier",
                "/collaborateurs/" + collaborateurId + "/modifier", "/affectations/" + affectationId + "/modifier"}) {
            var page = get(chemin);
            assertEquals(200, page.statusCode(), page.body());
        }

        succes("/restaurants/" + restaurantId + "/modifier", Map.of("nom", "Restaurant modifié " + suffixe,
            "adresse", "2 rue Exemple", "codePostal", "06100", "ville", "Nice"));
        succes("/fonctions/" + fonctionId + "/modifier", Map.of("intitule", "Poste modifié " + suffixe));
        succes("/collaborateurs/" + collaborateurId + "/modifier", Map.of("nom", "Nom " + suffixe,
            "prenom", "Camille", "email", "camille@example.test", "datePremiereEmbauche", "2026-01-02"));
        assertEquals("06100", restaurants.findById(restaurantId).orElseThrow().getCodePostal());
        assertEquals("Camille", collaborateurs.findById(collaborateurId).orElseThrow().getPrenom());
        assertTrue(fonctions.findById(fonctionId).orElseThrow().getIntitule().contains("modifié"));

        // Une fin antérieure au début et une référence inexistante doivent être refusées.
        champsAffectation.put("fin", "2026-01-01");
        var invalide = post("/affectations/" + affectationId + "/modifier", champsAffectation);
        assertEquals(200, invalide.statusCode());
        assertTrue(invalide.body().contains("La date de fin doit être postérieure"));
        assertNull(affectations.findById(affectationId).orElseThrow().getFin());
        champsAffectation.put("fin", "2026-12-31");
        champsAffectation.put("restaurantId", "9223372036854775807");
        var referenceInvalide = post("/affectations", champsAffectation);
        assertEquals(200, referenceInvalide.statusCode());
        assertTrue(referenceInvalide.body().contains("restaurant choisi n&#39;existe plus")
            || referenceInvalide.body().contains("restaurant choisi n'existe plus"));
        champsAffectation.put("restaurantId", restaurantId.toString());
        succes("/affectations/" + affectationId + "/modifier", champsAffectation);
        assertEquals("2026-12-31", affectations.findById(affectationId).orElseThrow().getFin().toString());
        var historique = get("/affectations");
        assertTrue(historique.body().contains("Camille"));
        assertTrue(historique.body().contains("31/12/2026"));

        // Suppression des parents refusée tant que leur affectation existe.
        succes("/restaurants/" + restaurantId + "/supprimer", Map.of());
        succes("/fonctions/" + fonctionId + "/supprimer", Map.of());
        succes("/collaborateurs/" + collaborateurId + "/supprimer", Map.of());
        assertTrue(restaurants.existsById(restaurantId));
        assertTrue(fonctions.existsById(fonctionId));
        assertTrue(collaborateurs.existsById(collaborateurId));

        succes("/affectations/" + affectationId + "/supprimer", Map.of());
        succes("/restaurants/" + restaurantId + "/supprimer", Map.of());
        succes("/fonctions/" + fonctionId + "/supprimer", Map.of());
        succes("/collaborateurs/" + collaborateurId + "/supprimer", Map.of());
        assertFalse(affectations.existsById(affectationId));
        assertFalse(restaurants.existsById(restaurantId));
        assertFalse(fonctions.existsById(fonctionId));
        assertFalse(collaborateurs.existsById(collaborateurId));
    }

    @Test void refuseUnEmailInvalideEtUnIdentifiantInexistant() throws Exception {
        long avant = collaborateurs.count();
        var invalide = post("/collaborateurs", Map.of("nom", "Test", "prenom", "Alex", "email", "invalide", "datePremiereEmbauche", "2026-01-01"));
        assertEquals(200, invalide.statusCode());
        assertTrue(invalide.body().contains("email doit être valide"));
        assertEquals(avant, collaborateurs.count());
        assertEquals(404, get("/restaurants/9223372036854775807/modifier").statusCode());
    }
}
