package wacdo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Données saisies par l'utilisateur : aucun identifiant de base dans ce formulaire.
public class RestaurantForm {
    @NotBlank(message = "Le nom du restaurant est obligatoire.")
    @Size(max = 255, message = "Le nom ne doit pas dépasser {max} caractères.")
    private String nom;

    @NotBlank(message = "L'adresse est obligatoire.")
    @Size(max = 255, message = "L'adresse ne doit pas dépasser {max} caractères.")
    private String adresse;

    @NotBlank(message = "Le code postal est obligatoire.")
    @Size(max = 255, message = "Le code postal ne doit pas dépasser {max} caractères.")
    private String codePostal;

    @NotBlank(message = "La ville est obligatoire.")
    @Size(max = 255, message = "La ville ne doit pas dépasser {max} caractères.")
    private String ville;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
}
