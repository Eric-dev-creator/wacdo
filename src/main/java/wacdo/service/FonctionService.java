package wacdo.service;

import java.util.List;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wacdo.entity.Fonction;
import wacdo.repository.FonctionRepository;

// Le service porte les opérations de l'application, indépendamment du navigateur.
// @Service permet à Spring de le créer et de le fournir au contrôleur.
@Service
public class FonctionService {
    private final FonctionRepository repository;
    private final Validator validator;

    public FonctionService(FonctionRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Transactional(readOnly = true)
    public List<Fonction> lister() {
        return repository.findAll(Sort.by("intitule").ascending());
    }

    @Transactional
    public Fonction creer(String intitule) {
        // On crée nous-mêmes une nouvelle entité : son identifiant sera attribué par MySQL.
        // Seul l'intitulé est recopié, jamais un objet complet reçu du formulaire.
        Fonction nouvelleFonction = new Fonction();
        nouvelleFonction.setIntitule(intitule);

        // Le service vérifie aussi les règles, même s'il est appelé sans contrôleur web.
        // Ici : intitulé obligatoire et longueur limitée par ReglesFonction,
        // après retrait des espaces aux extrémités.
        var erreurs = validator.validate(nouvelleFonction);
        if (!erreurs.isEmpty()) {
            throw new ConstraintViolationException(erreurs);
        }

        // L'enregistrement n'a lieu qu'après ces contrôles.
        return repository.save(nouvelleFonction);
    }
}
