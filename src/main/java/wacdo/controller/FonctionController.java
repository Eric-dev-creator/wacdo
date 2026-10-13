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

@Controller
public class FonctionController {
    private final FonctionRepository repository;

    public FonctionController(FonctionRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String accueil() { return "redirect:/fonctions"; }

    @GetMapping("/fonctions")
    public String liste(Model model) {
        model.addAttribute("fonction", new Fonction());
        return afficher(model);
    }

    @PostMapping("/fonctions")
    public String ajouter(@Valid @ModelAttribute("fonction") Fonction fonction,
                          BindingResult errors, Model model,
                          RedirectAttributes redirect) {
        if (errors.hasErrors()) { return afficher(model); }
        repository.save(fonction);
        redirect.addFlashAttribute("message", "La fonction a été enregistrée.");
        return "redirect:/fonctions";
    }

    private String afficher(Model model) {
        model.addAttribute("fonctions", repository.findAll(Sort.by("intitule").ascending()));
        return "fonctions";
    }
}
