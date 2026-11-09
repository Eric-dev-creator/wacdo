package wacdo.service;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wacdo.entity.Collaborateur;
import wacdo.repository.CollaborateurRepository;

@Service
public class CollaborateurService {
    private final CollaborateurRepository repository;
    private final Validator validator;

    public CollaborateurService(CollaborateurRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Transactional(readOnly = true)
    public List<Collaborateur> lister() {
        return repository.findAll(Sort.by("nom", "prenom"));
    }

    @Transactional(readOnly = true)
    public Collaborateur trouver(Long id) {
        return repository.findById(id).orElseThrow(DonneeIntrouvableException::new);
    }

    @Transactional
    public Collaborateur creer(String nom, String prenom, String email, LocalDate datePremiereEmbauche) {
        return renseigner(new Collaborateur(), nom, prenom, email, datePremiereEmbauche);
    }

    @Transactional
    public Collaborateur modifier(Long id, String nom, String prenom, String email, LocalDate datePremiereEmbauche) {
        return renseigner(trouver(id), nom, prenom, email, datePremiereEmbauche);
    }

    private Collaborateur renseigner(Collaborateur collaborateur, String nom, String prenom, String email, LocalDate date) {
        collaborateur.setNom(nom == null ? null : nom.strip());
        collaborateur.setPrenom(prenom == null ? null : prenom.strip());
        collaborateur.setEmail(email == null ? null : email.strip());
        collaborateur.setDatePremiereEmbauche(date);
        var erreurs = validator.validate(collaborateur);
        if (!erreurs.isEmpty()) throw new ConstraintViolationException(erreurs);
        return repository.save(collaborateur);
    }

    @Transactional
    public void supprimer(Long id) {
        Collaborateur collaborateur = trouver(id);
        if (!collaborateur.getAffectations().isEmpty()) {
            throw new OperationRefuseeException("Ce collaborateur possède des affectations : supprimez-les ou réaffectez-les d'abord.");
        }
        repository.delete(collaborateur);
    }
}
