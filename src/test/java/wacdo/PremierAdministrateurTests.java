package wacdo;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import jakarta.validation.Validator;
import wacdo.config.PremierAdministrateur;
import wacdo.repository.CollaborateurRepository;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "WACDO_ADMIN_EMAIL=premier@example.test", "WACDO_ADMIN_PASSWORD=Initialisation-Test-2026"})
@ActiveProfiles("test")
class PremierAdministrateurTests {
    @Autowired CollaborateurRepository repository;
    @Autowired PasswordEncoder encoder;
    @Autowired Validator validator;
    @LocalServerPort int port;
    @Test void initialiseUnCompteUtilisableSansStockerLeSecretEnClair() throws Exception {
        var compte = repository.findByEmailIgnoreCase("premier@example.test").getFirst();
        assertTrue(compte.isAdministrateur());
        assertTrue(encoder.matches("Initialisation-Test-2026", compte.getMotDePasse()));
        var client = ConnexionTest.client();
        var reponse = ConnexionTest.post(client,port,"/login",Map.of("username",compte.getEmail(),"password","Initialisation-Test-2026"),"/login");
        assertTrue(reponse.headers().firstValue("Location").orElseThrow().endsWith("/restaurants"));
        assertEquals(200, ConnexionTest.get(client,port,"/restaurants").statusCode());
    }
    @Test void neReinitialiseJamaisUnAdministrateurExistant() {
        long avant = repository.count();
        var initialisation = new PremierAdministrateur(repository,encoder,validator,"autre@example.test","AutreSecret-Test-2026");
        initialisation.run(new DefaultApplicationArguments(new String[0]));
        assertEquals(avant, repository.count());
        assertTrue(repository.findByEmailIgnoreCase("autre@example.test").isEmpty());
        assertTrue(encoder.matches("Initialisation-Test-2026",repository.findByEmailIgnoreCase("premier@example.test").getFirst().getMotDePasse()));
    }
}
