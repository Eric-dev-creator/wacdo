package wacdo.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import wacdo.service.OperationRefuseeException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import wacdo.form.RestaurantForm;
import wacdo.service.RestaurantService;

// Reçoit les requêtes HTTP et prépare les données pour la vue.
@Controller
public class RestaurantController {
    private final RestaurantService service;

    // Spring fournit le service au contrôleur.
    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    // Une visite de /restaurants déclenche cette méthode.
    @GetMapping("/restaurants")
    public String liste(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "") String nom, @org.springframework.web.bind.annotation.RequestParam(defaultValue = "") String codePostal, @org.springframework.web.bind.annotation.RequestParam(defaultValue = "") String ville, Model model) {
        model.addAttribute("restaurantForm",new RestaurantForm());
        model.addAttribute("restaurants",service.rechercher(nom,codePostal,ville));
        return "restaurants";
    }

    // Recevoir le formulaire quand l'utilisateur clique sur Ajouter.
    @PostMapping("/restaurants")
    public String ajouter(@Valid @ModelAttribute("restaurantForm") RestaurantForm formulaire,
                          BindingResult erreurs, Model model, RedirectAttributes redirect) {
        // Conserver la saisie et réafficher les messages si les données sont invalides.
        if (erreurs.hasErrors()) {
            return afficher(model);
        }

        service.creer(formulaire.getNom(), formulaire.getAdresse(),
            formulaire.getCodePostal(), formulaire.getVille());
        redirect.addFlashAttribute("message", "Le restaurant a été enregistré.");
        // Nouveau GET après le POST : actualiser la page ne répète pas l'ajout.
        return "redirect:/restaurants";
    }

    // Liste nécessaire au premier affichage comme au retour d'un formulaire invalide.
    @GetMapping("/restaurants/{id}/modifier")
    public String edition(@PathVariable("id") Long id, Model model) {
        var restaurant = service.trouver(id);
        var formulaire = new RestaurantForm();
        formulaire.setNom(restaurant.getNom());
        formulaire.setAdresse(restaurant.getAdresse());
        formulaire.setCodePostal(restaurant.getCodePostal());
        formulaire.setVille(restaurant.getVille());
        model.addAttribute("restaurantForm", formulaire);
        model.addAttribute("editionId", id);
        return afficher(model);
    }

    @PostMapping("/restaurants/{id}/modifier")
    public String modifier(@PathVariable("id") Long id,
            @Valid @ModelAttribute("restaurantForm") RestaurantForm formulaire,
            BindingResult erreurs, Model model, RedirectAttributes redirect) {
        service.trouver(id);
        if (erreurs.hasErrors()) {
            model.addAttribute("editionId", id);
            return afficher(model);
        }
        service.modifier(id, formulaire.getNom(), formulaire.getAdresse(), formulaire.getCodePostal(), formulaire.getVille());
        redirect.addFlashAttribute("message", "Le restaurant a été modifié.");
        return "redirect:/restaurants";
    }

    @PostMapping("/restaurants/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            service.supprimer(id);
            redirect.addFlashAttribute("message", "Le restaurant a été supprimé.");
        } catch (OperationRefuseeException erreur) {
            redirect.addFlashAttribute("erreur", erreur.getMessage());
        }
        return "redirect:/restaurants";
    }

    private String afficher(Model model) {
        // Demander la liste au service et la transmettre à Thymeleaf.
        model.addAttribute("restaurants", service.lister());
        // Nom du template : src/main/resources/templates/restaurants.html.
        return "restaurants";
    }
}
