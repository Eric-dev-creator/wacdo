package wacdo.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "affectations")
@Getter
@Setter
@NoArgsConstructor
public class Affectation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collaborateur_id", nullable = false)
    private Collaborateur collaborateur;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fonction_id", nullable = false)
    private Fonction fonction;

    @NotNull
    private LocalDate debut;
    private LocalDate fin;

    @AssertTrue(message = "La date de fin doit être postérieure ou égale au début.")
    public boolean isDatesCoherentes() {
        return debut == null || fin == null || !fin.isBefore(debut);
    }

    @Transient
    public String getEtat() {
        var aujourdHui = LocalDate.now();
        if (debut != null && debut.isAfter(aujourdHui)) return "À venir";
        if (fin != null && fin.isBefore(aujourdHui)) return "Terminée";
        return "En cours";
    }
}
