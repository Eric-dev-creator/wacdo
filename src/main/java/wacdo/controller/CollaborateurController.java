package wacdo.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import wacdo.form.CollaborateurForm;
import wacdo.service.CollaborateurService;
import wacdo.service.OperationRefuseeException;

@Controller
public class CollaborateurController {
    private final CollaborateurService service;
    public CollaborateurController(CollaborateurService service) { this.service = service; }

    @GetMapping("/collaborateurs")
    public String liste(@RequestParam(defaultValue = "") String nom, @RequestParam(defaultValue = "") String prenom, @RequestParam(defaultValue = "") String email, @RequestParam(defaultValue = "false") boolean nonAffectes, Model model) {
        model.addAttribute("collaborateurForm",new CollaborateurForm());
        model.addAttribute("collaborateurs",service.rechercher(nom,prenom,email,nonAffectes));
        return "collaborateurs";
    }

    @PostMapping("/collaborateurs")
    public String creer(@Valid @ModelAttribute("collaborateurForm") CollaborateurForm formulaire,
                        BindingResult erreurs, Model model, RedirectAttributes redirect) {
        if (erreurs.hasErrors()) return afficher(model);
        service.creer(formulaire.getNom(), formulaire.getPrenom(), formulaire.getEmail(), formulaire.getDatePremiereEmbauche());
        redirect.addFlashAttribute("message", "Le collaborateur a été enregistré.");
        return "redirect:/collaborateurs";
    }

    @GetMapping("/collaborateurs/{id}/modifier")
    public String edition(@PathVariable("id") Long id, Model model) {
        var collaborateur = service.trouver(id);
        var formulaire = new CollaborateurForm();
        formulaire.setNom(collaborateur.getNom());
        formulaire.setPrenom(collaborateur.getPrenom());
        formulaire.setEmail(collaborateur.getEmail());
        formulaire.setDatePremiereEmbauche(collaborateur.getDatePremiereEmbauche());
        model.addAttribute("collaborateurForm", formulaire);
        model.addAttribute("editionId", id);
        return afficher(model);
    }

    @PostMapping("/collaborateurs/{id}/modifier")
    public String modifier(@PathVariable("id") Long id,
            @Valid @ModelAttribute("collaborateurForm") CollaborateurForm formulaire,
            BindingResult erreurs, Model model, RedirectAttributes redirect) {
        service.trouver(id);
        if (erreurs.hasErrors()) {
            model.addAttribute("editionId", id);
            return afficher(model);
        }
        service.modifier(id, formulaire.getNom(), formulaire.getPrenom(), formulaire.getEmail(), formulaire.getDatePremiereEmbauche());
        redirect.addFlashAttribute("message", "Le collaborateur a été modifié.");
        return "redirect:/collaborateurs";
    }

    @PostMapping("/collaborateurs/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.supprimer(id);
            redirect.addFlashAttribute("message", "Le collaborateur a été supprimé.");
        } catch (OperationRefuseeException erreur) {
            redirect.addFlashAttribute("erreur", erreur.getMessage());
        }
        return "redirect:/collaborateurs";
    }

    private String afficher(Model model) {
        model.addAttribute("collaborateurs", service.lister());
        return "collaborateurs";
    }
}
