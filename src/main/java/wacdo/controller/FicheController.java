package wacdo.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import wacdo.form.FiltreAffectation;
import wacdo.service.*;

@Controller
public class FicheController {
    private final RestaurantService restaurants;
    private final CollaborateurService collaborateurs;
    private final AffectationService affectations;
    public FicheController(RestaurantService restaurants, CollaborateurService collaborateurs, AffectationService affectations) {
        this.restaurants=restaurants; this.collaborateurs=collaborateurs; this.affectations=affectations;
    }
    @GetMapping("/restaurants/{id}")
    public String restaurant(@PathVariable("id") Long id, @Valid @ModelAttribute("filtres") FiltreAffectation filtres,
            BindingResult erreurs, Model model) {
        model.addAttribute("restaurant",restaurants.trouver(id));
        // L'identifiant du chemin impose le périmètre, même si la requête contient un autre id.
        filtres.setRestaurantId(id); filtres.setCollaborateurId(null);
        model.addAttribute("affectations",erreurs.hasErrors()?List.of():affectations.rechercher(filtres));
        return "restaurant-detail";
    }
    @GetMapping("/collaborateurs/{id}")
    public String collaborateur(@PathVariable("id") Long id, @Valid @ModelAttribute("filtres") FiltreAffectation filtres,
            BindingResult erreurs, Model model) {
        model.addAttribute("collaborateur",collaborateurs.trouver(id));
        filtres.setCollaborateurId(id); filtres.setRestaurantId(null);
        model.addAttribute("affectations",erreurs.hasErrors()?List.of():affectations.rechercher(filtres));
        return "collaborateur-detail";
    }
}
