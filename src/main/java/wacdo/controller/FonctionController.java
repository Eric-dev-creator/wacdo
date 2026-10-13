package wacdo.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import wacdo.entity.Fonction;
import wacdo.repository.FonctionRepository;

// Le contrôleur fait le lien entre les demandes HTTP, les données et la vue HTML.
// @Controller permet à Spring de découvrir cette classe et ses routes.
@Controller
public class FonctionController {
    private final FonctionRepository repository;

    // Injection de dépendances : Spring fournit le repository au constructeur.
    // Nous n'avons pas besoin de le fabriquer avec « new ».
    public FonctionController(FonctionRepository repository) {
        this.repository = repository;
    }

    // Une visite de l'accueil redirige le navigateur vers la liste des fonctions.
    @GetMapping("/")
    public String accueil() { return "redirect:/fonctions"; }

    // GET = consulter une page. Cette méthode prépare un formulaire vide.
    // Le Model est le sac de données transmis à la vue Thymeleaf.
    @GetMapping("/fonctions")
    public String liste(Model model) {
        // « fonction » au singulier est l'objet associé au formulaire d'ajout.
        model.addAttribute("fonction", new Fonction());
        return afficher(model);
    }

    // POST = recevoir ici les données envoyées par le bouton Ajouter.
    // @ModelAttribute relie les champs du formulaire à l'objet Fonction.
    // @Valid vérifie @NotBlank et @Size ; BindingResult recueille les erreurs.
    @PostMapping("/fonctions")
    public String ajouter(@Valid @ModelAttribute("fonction") Fonction fonction,
                          BindingResult errors, Model model,
                          RedirectAttributes redirect) {
        // En cas d'erreur, réafficher la page avec le formulaire et ses messages.
        // Aucun enregistrement n'est effectué dans cette branche.
        if (errors.hasErrors()) { return afficher(model); }
        // JPA enregistre le nouveau poste dans MySQL.
        repository.save(fonction);
        // Le message flash reste disponible pour la demande après redirection.
        redirect.addFlashAttribute("message", "La fonction a été enregistrée.");
        // Après le POST, demander un GET : actualiser la page ne répète pas l'ajout.
        return "redirect:/fonctions";
    }

    // Partie commune à l'affichage initial et au retour d'un formulaire invalide.
    private String afficher(Model model) {
        // « fonctions » au pluriel est la liste issue de MySQL, triée par intitulé.
        model.addAttribute("fonctions", repository.findAll(Sort.by("intitule").ascending()));
        // Nom de la vue : Spring cherche templates/fonctions.html.
        return "fonctions";
    }
}
