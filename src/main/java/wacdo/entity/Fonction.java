// Ce package rassemble les objets qui représentent les données métier.
package wacdo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Une Fonction représente un poste, par exemple « Manager ».
// @Entity indique à JPA que ces objets peuvent être enregistrés en base.
@Entity
// Chaque objet enregistré correspond à une ligne de la table « fonctions ».
@Table(name = "fonctions")
public class
Fonction {
    // Clé primaire : identifiant unique d'une ligne.
    // MySQL attribue sa valeur automatiquement lors de l'insertion.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Validation Java : refuser les valeurs nulles, vides ou composées d'espaces,
    // ainsi que les intitulés de plus de 100 caractères.
    @NotBlank(message = "L'intitulé est obligatoire.")
    @Size(max = 100, message = "L'intitulé ne doit pas dépasser 100 caractères.")
    // Mapping SQL : colonne obligatoire, d'une longueur maximale de 100.
    @Column(nullable = false, length = 100)
    private String intitule;

    // Constructeur vide utilisé notamment par JPA pour créer l'objet.
    public Fonction() {}

    // Les getters permettent de lire les données, notamment depuis Thymeleaf.
    public Long getId() { return id; }
    public String getIntitule() { return intitule; }
    // Le setter reçoit le texte du formulaire et retire les espaces aux extrémités.
    public void setIntitule(String intitule) {
        this.intitule = intitule == null ? null : intitule.strip();
    }
}
