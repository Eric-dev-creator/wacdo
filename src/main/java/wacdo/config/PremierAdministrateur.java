package wacdo.config;

import java.time.LocalDate;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import wacdo.entity.Collaborateur;
import wacdo.repository.CollaborateurRepository;
import wacdo.service.CompteService;

@Component
public class PremierAdministrateur implements ApplicationRunner {
    private final CollaborateurRepository repository;
    private final PasswordEncoder encoder;
    private final Validator validator;
    private final String email;
    private final String motDePasse;
    public PremierAdministrateur(CollaborateurRepository repository, PasswordEncoder encoder, Validator validator,
            @Value("${WACDO_ADMIN_EMAIL:}") String email, @Value("${WACDO_ADMIN_PASSWORD:}") String motDePasse) {
        this.repository = repository; this.encoder = encoder; this.validator = validator;
        this.email = email.strip(); this.motDePasse = motDePasse;
    }
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Aucun compte ni mot de passe par défaut : initialisation sur demande explicite.
        if (email.isEmpty() && motDePasse.isEmpty()) return;
        if (repository.existsByAdministrateurTrue()) return;
        CompteService.verifierMotDePasse(motDePasse);
        if (email.isBlank() || !repository.findByEmailIgnoreCase(email).isEmpty()) {
            throw new IllegalStateException("Utilisez une adresse email valide et non encore attribuée pour le premier administrateur.");
        }
        var compte = new Collaborateur();
        compte.setNom("Administrateur"); compte.setPrenom("Wacdo");
        compte.setEmail(email); compte.setDatePremiereEmbauche(LocalDate.now());
        compte.setAdministrateur(true); compte.setMotDePasse(encoder.encode(motDePasse));
        if (!validator.validate(compte).isEmpty()) throw new IllegalStateException("Adresse email du premier administrateur invalide.");
        repository.save(compte);
    }
}
