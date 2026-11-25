package wacdo.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import wacdo.form.AffectationForm;
import wacdo.service.*;

@Controller
public class AffectationController {
    private final AffectationService service;
    private final CollaborateurService collaborateurs;
    private final RestaurantService restaurants;
    private final FonctionService fonctions;

    public AffectationController(AffectationService service, CollaborateurService collaborateurs,
                                 RestaurantService restaurants, FonctionService fonctions) {
        this.service = service;
        this.collaborateurs = collaborateurs;
        this.restaurants = restaurants;
        this.fonctions = fonctions;
    }

    @GetMapping("/affectations")
    public String liste(@Valid @ModelAttribute("filtres") wacdo.form.FiltreAffectation filtres,
            BindingResult erreurs, Model model) {
        var nouveau = new AffectationForm();
        nouveau.setRestaurantId(filtres.getRestaurantId());
        nouveau.setCollaborateurId(filtres.getCollaborateurId());
        model.addAttribute("affectationForm", nouveau);
        afficher(model);
        model.addAttribute("affectations",erreurs.hasErrors()?java.util.List.of():service.rechercher(filtres));
        return "affectations";
    }

    @PostMapping("/affectations")
    public String creer(@Valid @ModelAttribute("affectationForm") AffectationForm formulaire,
                        BindingResult erreurs, Model model, RedirectAttributes redirect) {
        if (erreurs.hasErrors()) return afficher(model);
        try {
            service.creer(formulaire.getCollaborateurId(), formulaire.getRestaurantId(), formulaire.getFonctionId(),
                formulaire.getDebut(), formulaire.getFin());
        } catch (OperationRefuseeException erreur) {
            erreurs.reject("reference", erreur.getMessage());
            return afficher(model);
        }
        redirect.addFlashAttribute("message", "L'affectation a été enregistrée.");
        return "redirect:/affectations";
    }

    @GetMapping("/affectations/{id}/modifier")
    public String edition(@PathVariable("id") Long id, Model model) {
        var affectation = service.trouver(id);
        var formulaire = new AffectationForm();
        formulaire.setCollaborateurId(affectation.getCollaborateur().getId());
        formulaire.setRestaurantId(affectation.getRestaurant().getId());
        formulaire.setFonctionId(affectation.getFonction().getId());
        formulaire.setDebut(affectation.getDebut());
        formulaire.setFin(affectation.getFin());
        model.addAttribute("affectationForm", formulaire);
        model.addAttribute("editionId", id);
        return afficher(model);
    }

    @PostMapping("/affectations/{id}/modifier")
    public String modifier(@PathVariable("id") Long id,
            @Valid @ModelAttribute("affectationForm") AffectationForm formulaire,
            BindingResult erreurs, Model model, RedirectAttributes redirect) {
        service.trouver(id);
        model.addAttribute("editionId", id);
        if (erreurs.hasErrors()) return afficher(model);
        try {
            service.modifier(id, formulaire.getCollaborateurId(), formulaire.getRestaurantId(), formulaire.getFonctionId(),
                formulaire.getDebut(), formulaire.getFin());
        } catch (OperationRefuseeException erreur) {
            erreurs.reject("reference", erreur.getMessage());
            return afficher(model);
        }
        redirect.addFlashAttribute("message", "L'affectation a été modifiée.");
        return "redirect:/affectations";
    }

    @PostMapping("/affectations/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, RedirectAttributes redirect) {
        service.supprimer(id);
        redirect.addFlashAttribute("message", "L'affectation a été supprimée.");
        return "redirect:/affectations";
    }

    private String afficher(Model model) {
        if (!model.containsAttribute("filtres")) model.addAttribute("filtres",new wacdo.form.FiltreAffectation());
        model.addAttribute("affectations", service.lister());
        model.addAttribute("collaborateurs", collaborateurs.lister());
        model.addAttribute("restaurants", restaurants.lister());
        model.addAttribute("fonctions", fonctions.lister());
        return "affectations";
    }
}
