package wacdo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.OneToMany;

// Cette classe peut être enregistrée par JPA.
@Entity
// Nom de la table dans la base de données.
@Table(name = "restaurants")
public class Restaurant {

    // Clé primaire : identifiant unique du restaurant.
    @Id
    // La base attribue cet identifiant lors de l’insertion.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Validation : refuser null, un texte vide ou uniquement des espaces.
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

    @OneToMany(mappedBy = "restaurant")
    private List<Affectation> affectations = new ArrayList<>();

    public List<Affectation> getAffectations() { return affectations; }

    // Lire l’identifiant ; aucun setter car la base lui attribue sa valeur.
    public Long getId() {
        return id;
    }

    // Getter : lire le nom de cet objet.
    public String getNom() {
        return nom;
    }

    // Setter : remplacer le nom de cet objet par la valeur reçue.
    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }
}
