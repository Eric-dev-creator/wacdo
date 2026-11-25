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
    public List<Collaborateur> rechercher(String nom, String prenom, String email, boolean nonAffectes) {
        if (CriteresRecherche.vide(nom) && CriteresRecherche.vide(prenom) && CriteresRecherche.vide(email) && !nonAffectes) return lister();
        return repository.findAll(CriteresRecherche.collaborateurs(nom,prenom,email,nonAffectes,java.time.LocalDate.now()),Sort.by("nom","prenom","id"));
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
        String adresse = email == null ? null : email.strip();
        if (adresse != null && repository.findByEmailIgnoreCase(adresse).stream()
                .anyMatch(existant -> !existant.getId().equals(collaborateur.getId()))) {
            throw new OperationRefuseeException("Cette adresse email est déjà utilisée par un autre collaborateur.");
        }
        if (collaborateur.isAdministrateur() && !collaborateur.getEmail().equalsIgnoreCase(adresse)) {
            throw new OperationRefuseeException("Désactivez les droits administrateur avant de changer l'adresse email du compte.");
        }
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
        if (collaborateur.isAdministrateur()) {
            throw new OperationRefuseeException("Désactivez les droits administrateur avant de supprimer ce collaborateur.");
        }
        if (!collaborateur.getAffectations().isEmpty()) {
            throw new OperationRefuseeException("Ce collaborateur possède des affectations : supprimez-les ou réaffectez-les d'abord.");
        }
        repository.delete(collaborateur);
    }
}
