package wacdo.service;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wacdo.entity.Affectation;
import wacdo.repository.*;

@Service
public class AffectationService {
    private final AffectationRepository repository;
    private final CollaborateurRepository collaborateurs;
    private final RestaurantRepository restaurants;
    private final FonctionRepository fonctions;
    private final Validator validator;

    public AffectationService(AffectationRepository repository, CollaborateurRepository collaborateurs,
                             RestaurantRepository restaurants, FonctionRepository fonctions, Validator validator) {
        this.repository = repository;
        this.collaborateurs = collaborateurs;
        this.restaurants = restaurants;
        this.fonctions = fonctions;
        this.validator = validator;
    }

    @Transactional(readOnly = true)
    public List<Affectation> rechercher(wacdo.form.FiltreAffectation filtres) {
        return repository.findAll(CriteresRecherche.affectations(filtres,LocalDate.now()),org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"debut","id"));
    }

    @Transactional(readOnly = true)
    public List<Affectation> lister() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Affectation trouver(Long id) {
        return repository.findById(id).orElseThrow(DonneeIntrouvableException::new);
    }

    @Transactional
    public Affectation creer(Long collaborateurId, Long restaurantId, Long fonctionId, LocalDate debut, LocalDate fin) {
        return renseigner(new Affectation(), collaborateurId, restaurantId, fonctionId, debut, fin);
    }

    @Transactional
    public Affectation modifier(Long id, Long collaborateurId, Long restaurantId, Long fonctionId, LocalDate debut, LocalDate fin) {
        return renseigner(trouver(id), collaborateurId, restaurantId, fonctionId, debut, fin);
    }

    private Affectation renseigner(Affectation affectation, Long collaborateurId, Long restaurantId,
                                   Long fonctionId, LocalDate debut, LocalDate fin) {
        if (collaborateurId == null || restaurantId == null || fonctionId == null) {
            throw new OperationRefuseeException("Choisissez un collaborateur, un restaurant et une fonction.");
        }
        affectation.setCollaborateur(collaborateurs.findById(collaborateurId).orElseThrow(() ->
            new OperationRefuseeException("Le collaborateur choisi n'existe plus.")));
        affectation.setRestaurant(restaurants.findById(restaurantId).orElseThrow(() ->
            new OperationRefuseeException("Le restaurant choisi n'existe plus.")));
        affectation.setFonction(fonctions.findById(fonctionId).orElseThrow(() ->
            new OperationRefuseeException("La fonction choisie n'existe plus.")));
        affectation.setDebut(debut);
        affectation.setFin(fin);
        var erreurs = validator.validate(affectation);
        if (!erreurs.isEmpty()) throw new ConstraintViolationException(erreurs);
        return repository.save(affectation);
    }

    @Transactional
    public void supprimer(Long id) { repository.delete(trouver(id)); }
}
