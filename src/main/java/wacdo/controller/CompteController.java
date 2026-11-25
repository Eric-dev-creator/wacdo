package wacdo.controller;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import wacdo.form.CompteForm;
import wacdo.service.*;

@Controller
public class CompteController {
    private final CollaborateurService collaborateurs;
    private final CompteService comptes;
    public CompteController(CollaborateurService collaborateurs, CompteService comptes) {
        this.collaborateurs = collaborateurs; this.comptes = comptes;
    }
    @GetMapping("/login")
    public String connexion() { return "login"; }
    @GetMapping("/comptes/{id}")
    public String edition(@PathVariable("id") Long id, Model model) {
        var compte = collaborateurs.trouver(id);
        var form = new CompteForm(); form.setAdministrateur(compte.isAdministrateur());
        model.addAttribute("compteForm", form);
        model.addAttribute("collaborateur", compte);
        return "compte";
    }
    @PostMapping("/comptes/{id}")
    public String enregistrer(@PathVariable("id") Long id, @ModelAttribute("compteForm") CompteForm form,
            BindingResult erreurs, Principal principal, Model model, RedirectAttributes redirect) {
        try {
            comptes.configurer(id, form.isAdministrateur(), form.getMotDePasse(), principal.getName());
        } catch (OperationRefuseeException erreur) {
            form.setMotDePasse("");
            erreurs.reject("compte", erreur.getMessage());
            model.addAttribute("collaborateur", collaborateurs.trouver(id));
            return "compte";
        }
        redirect.addFlashAttribute("message", "Les droits du collaborateur ont été enregistrés.");
        return "redirect:/collaborateurs";
    }
}
