// Ce package rassemble les objets qui représentent les données métier.
package wacdo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import wacdo.validation.ReglesFonction;
import java.util.ArrayList;
import java.util.List;

// Une Fonction représente un poste, par exemple « Manager ».
// @Entity indique à JPA que ces objets peuvent être enregistrés en base.
@Entity
// Chaque objet enregistré correspond à une ligne de la table « fonctions ».
@Table(name = "fonctions")
// Lombok génère getId() et getIntitule() à la compilation, pour lire les données.
// Aucun setter n'est généré pour l'identifiant : MySQL reste chargé de l'attribuer.
@Getter
// Lombok génère le constructeur vide public Fonction(), nécessaire à JPA.
@NoArgsConstructor
public class Fonction {
    // Clé primaire : identifiant unique d'une ligne.
    // MySQL attribue sa valeur automatiquement lors de l'insertion.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Validation Java : refuser les valeurs nulles, vides ou composées d'espaces,
    // ainsi que les intitulés dépassant la limite définie dans ReglesFonction.
    @NotBlank(message = ReglesFonction.INTITULE_OBLIGATOIRE)
    @Size(max = ReglesFonction.INTITULE_MAX, message = ReglesFonction.INTITULE_TROP_LONG)
    // Mapping SQL : même limite pour la colonne. Une base existante nécessite
    // une migration contrôlée si sa structure doit changer (pas de réduction automatique).
    @Column(nullable = false, length = ReglesFonction.INTITULE_MAX)
    private String intitule;

    @OneToMany(mappedBy = "fonction")
    private List<Affectation> affectations = new ArrayList<>();

    // Ce setter reste écrit à la main : il retire les espaces aux extrémités.
    // Un setter standard généré par Lombok ne ferait pas ce nettoyage.
    public void setIntitule(String intitule) {
        this.intitule = ReglesFonction.normaliserIntitule(intitule);
    }
}
