package wacdo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "fonctions")
public class Fonction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'intitulé est obligatoire.")
    @Size(max = 100, message = "L'intitulé ne doit pas dépasser 100 caractères.")
    @Column(nullable = false, length = 100)
    private String intitule;

    public Fonction() {}

    public Long getId() { return id; }
    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) {
        this.intitule = intitule == null ? null : intitule.strip();
    }
}
