package wacdo.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import wacdo.form.FonctionForm;
import wacdo.service.FonctionService;
import wacdo.validation.ReglesFonction;
import wacdo.service.OperationRefuseeException;

// Le contrôleur fait le lien entre les demandes HTTP, les données et la vue HTML.
// @Controller permet à Spring de découvrir cette classe et ses routes.
@Controller
public class FonctionController {
    private final FonctionService service;

    // Injection de dépendances : Spring fournit le service au constructeur.
    // Nous n'avons pas besoin de le fabriquer avec « new ».
    public FonctionController(FonctionService service) {
        this.service = service;
    }

    // Une visite de l'accueil redirige le navigateur vers la liste des fonctions.
    @GetMapping("/")
    public String accueil() { return "redirect:/fonctions"; }

    // GET = consulter une page. Cette méthode prépare un formulaire vide.
    // Le Model est le sac de données transmis à la vue Thymeleaf.
    @GetMapping("/fonctions")
    public String liste(Model model) {
        // « fonction » au singulier est l'objet associé au formulaire d'ajout.
        model.addAttribute("fonction", new FonctionForm());
        return afficher(model);
    }

    // POST = recevoir ici les données envoyées par le bouton Ajouter.
    // @ModelAttribute reçoit un DTO de formulaire, pas une entité de la base.
    // @Valid vérifie @NotBlank et @Size ; BindingResult recueille les erreurs.
    @PostMapping("/fonctions")
    public String ajouter(@Valid @ModelAttribute("fonction") FonctionForm fonction,
                          BindingResult errors, Model model,
                          RedirectAttributes redirect) {
        // En cas d'erreur, réafficher la page avec le formulaire et ses messages.
        // Aucun enregistrement n'est effectué dans cette branche.
        if (errors.hasErrors()) { return afficher(model); }
        // Le contrôleur transmet uniquement l'intitulé au service.
        // Le service contrôle les données et crée l'entité avant de demander l'enregistrement.
        service.creer(fonction.getIntitule());
        // Le message flash reste disponible pour la demande après redirection.
        redirect.addFlashAttribute("message", "La fonction a été enregistrée.");
        // Après le POST, demander un GET : actualiser la page ne répète pas l'ajout.
        return "redirect:/fonctions";
    }

    // Partie commune à l'affichage initial et au retour d'un formulaire invalide.
    @GetMapping("/fonctions/{id}/modifier")
    public String edition(@PathVariable("id") Long id, Model model) {
        var formulaire = new FonctionForm();
        formulaire.setIntitule(service.trouver(id).getIntitule());
        model.addAttribute("fonction", formulaire);
        model.addAttribute("editionId", id);
        return afficher(model);
    }

    @PostMapping("/fonctions/{id}/modifier")
    public String modifier(@PathVariable("id") Long id,
            @Valid @ModelAttribute("fonction") FonctionForm formulaire,
            BindingResult erreurs, Model model, RedirectAttributes redirect) {
        service.trouver(id);
        if (erreurs.hasErrors()) {
            model.addAttribute("editionId", id);
            return afficher(model);
        }
        service.modifier(id, formulaire.getIntitule());
        redirect.addFlashAttribute("message", "La fonction a été modifiée.");
        return "redirect:/fonctions";
    }

    @PostMapping("/fonctions/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.supprimer(id);
            redirect.addFlashAttribute("message", "La fonction a été supprimée.");
        } catch (OperationRefuseeException erreur) {
            redirect.addFlashAttribute("erreur", erreur.getMessage());
        }
        return "redirect:/fonctions";
    }

    private String afficher(Model model) {
        // Le HTML reçoit la même limite que les validations Java, y compris après une erreur.
        model.addAttribute("intituleMax", ReglesFonction.INTITULE_MAX);
        // « fonctions » au pluriel est la liste issue de MySQL, triée par intitulé.
        model.addAttribute("fonctions", service.lister());
        // Nom de la vue : Spring cherche templates/fonctions.html.
        return "fonctions";
    }
}
