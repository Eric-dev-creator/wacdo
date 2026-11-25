package wacdo.service;

import java.util.List;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wacdo.entity.Restaurant;
import wacdo.repository.RestaurantRepository;

// Le service coordonne les opérations sur les restaurants.
@Service
public class RestaurantService {
    private final RestaurantRepository repository;
    private final Validator validator;

    // Spring fournit le repository et le moteur de validation au constructeur.
    public RestaurantService(RestaurantRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    // Consulter les données sans demander de modification.
    @Transactional(readOnly = true)
    public List<Restaurant> rechercher(String nom, String codePostal, String ville) {
        if (CriteresRecherche.vide(nom) && CriteresRecherche.vide(codePostal) && CriteresRecherche.vide(ville)) return lister();
        return repository.findAll(CriteresRecherche.restaurants(nom,codePostal,ville),org.springframework.data.domain.Sort.by("nom","id"));
    }

    @Transactional(readOnly = true)
    public List<Restaurant> lister() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Restaurant trouver(Long id) {
        return repository.findById(id).orElseThrow(DonneeIntrouvableException::new);
    }

    @Transactional
    public Restaurant modifier(Long id, String nom, String adresse, String codePostal, String ville) {
        Restaurant restaurant = trouver(id);
        restaurant.setNom(nom);
        restaurant.setAdresse(adresse);
        restaurant.setCodePostal(codePostal);
        restaurant.setVille(ville);
        var erreurs = validator.validate(restaurant);
        if (!erreurs.isEmpty()) throw new ConstraintViolationException(erreurs);
        return repository.save(restaurant);
    }

    @Transactional
    public void supprimer(Long id) {
        Restaurant restaurant = trouver(id);
        if (!restaurant.getAffectations().isEmpty()) {
            throw new OperationRefuseeException("Ce restaurant possède des affectations : supprimez-les ou réaffectez-les d'abord.");
        }
        repository.delete(restaurant);
    }

    @Transactional
    public Restaurant creer(String nom, String adresse, String codePostal, String ville) {
        // Préparer un nouvel objet en mémoire, sans attribuer son identifiant.
        Restaurant restaurant = new Restaurant();
        restaurant.setNom(nom);
        restaurant.setAdresse(adresse);
        restaurant.setCodePostal(codePostal);
        restaurant.setVille(ville);

        // Déclencher les contrôles @NotBlank définis dans l'entité.
        var erreurs = validator.validate(restaurant);
        if (!erreurs.isEmpty()) {
            throw new ConstraintViolationException(erreurs);
        }

        // Demander l'enregistrement uniquement si les données sont valides.
        return repository.save(restaurant);
    }
}
