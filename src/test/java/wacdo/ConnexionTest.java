package wacdo;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import wacdo.entity.Collaborateur;
import wacdo.repository.CollaborateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

final class ConnexionTest {
    static final String EMAIL = "admin-securite@example.test";
    static final String PASSWORD = "MotDePasseTest-2026";
    static void preparer(CollaborateurRepository repository, PasswordEncoder encoder) {
        if (!repository.findByEmailIgnoreCase(EMAIL).isEmpty()) return;
        var admin = new Collaborateur();
        admin.setNom("Admin test"); admin.setPrenom("Alex"); admin.setEmail(EMAIL);
        admin.setDatePremiereEmbauche(java.time.LocalDate.of(2026, 1, 1));
        admin.setAdministrateur(true); admin.setMotDePasse(encoder.encode(PASSWORD));
        repository.saveAndFlush(admin);
    }
    static HttpClient client() { return HttpClient.newBuilder().cookieHandler(new CookieManager()).build(); }
    static HttpResponse<String> get(HttpClient client, int port, String chemin) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + chemin)).build(), HttpResponse.BodyHandlers.ofString());
    }
    static HttpResponse<String> post(HttpClient client, int port, String chemin, Map<String,String> champs, String page) throws Exception {
        var reponse = get(client, port, page);
        assertEquals(200, reponse.statusCode(), reponse.body());
        var token = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(reponse.body());
        assertTrue(token.find(), "Jeton CSRF absent");
        var valeurs = new java.util.LinkedHashMap<>(champs); valeurs.put("_csrf", token.group(1));
        String corps = valeurs.entrySet().stream().map(e -> encoder(e.getKey()) + "=" + encoder(e.getValue())).collect(Collectors.joining("&"));
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + chemin))
            .header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(corps)).build(), HttpResponse.BodyHandlers.ofString());
    }
    static void connecter(HttpClient client, int port) throws Exception {
        var reponse = post(client, port, "/login", Map.of("username", EMAIL, "password", PASSWORD), "/login");
        assertEquals(302, reponse.statusCode());
        assertTrue(reponse.headers().firstValue("Location").orElseThrow().endsWith("/restaurants"));
    }
    static String encoder(String valeur) { return URLEncoder.encode(valeur, StandardCharsets.UTF_8); }
}
