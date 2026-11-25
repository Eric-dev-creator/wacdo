package wacdo.service;

import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import wacdo.repository.CollaborateurRepository;

@Service
public class CompteService implements UserDetailsService {
    private final CollaborateurRepository repository;
    private final PasswordEncoder encoder;
    public CompteService(CollaborateurRepository repository, PasswordEncoder encoder) {
        this.repository = repository; this.encoder = encoder;
    }
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        var comptes = repository.findByEmailIgnoreCase(email.strip());
        if (comptes.size() != 1) throw new UsernameNotFoundException("Compte indisponible");
        var compte = comptes.getFirst();
        if (!compte.isAdministrateur() || compte.getMotDePasse() == null || compte.getMotDePasse().isBlank()) {
            throw new UsernameNotFoundException("Compte indisponible");
        }
        return User.withUsername(compte.getEmail().toLowerCase(Locale.ROOT))
            .password(compte.getMotDePasse()).roles("ADMIN").build();
    }
    @Transactional
    public void configurer(Long id, boolean administrateur, String motDePasse, String emailConnecte) {
        var compte = repository.findById(id).orElseThrow(DonneeIntrouvableException::new);
        if (compte.getEmail().equalsIgnoreCase(emailConnecte)) {
            throw new OperationRefuseeException("Votre propre compte ne peut pas être modifié depuis cet écran.");
        }
        if (administrateur && repository.findByEmailIgnoreCase(compte.getEmail()).size() != 1) {
            throw new OperationRefuseeException("Cette adresse email est partagée par plusieurs collaborateurs. Corrigez-la avant d'activer le compte.");
        }
        if (motDePasse != null && !motDePasse.isEmpty()) {
            verifierMotDePasse(motDePasse);
            compte.setMotDePasse(encoder.encode(motDePasse));
        }
        if (administrateur && (compte.getMotDePasse() == null || compte.getMotDePasse().isBlank())) {
            throw new OperationRefuseeException("Un mot de passe est obligatoire pour activer un administrateur.");
        }
        compte.setAdministrateur(administrateur);
        if (!administrateur) compte.setMotDePasse(null);
        repository.save(compte);
    }
    public static void verifierMotDePasse(String motDePasse) {
        int octets = motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        if (motDePasse.isBlank() || motDePasse.length() < 12 || octets > 72) {
            throw new OperationRefuseeException("Le mot de passe doit contenir au moins 12 caractères et au plus 72 octets UTF-8.");
        }
    }
}
