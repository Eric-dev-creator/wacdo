package wacdo.form;
import java.time.LocalDate;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
@Getter @Setter
public class FiltreAffectation {
    private String poste;
    private String nom;
    private String ville;
    private Long restaurantId;
    private Long collaborateurId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate debutMin;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate debutMax;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate finMin;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate finMax;
    @Pattern(regexp = "toutes|encours|passees|futures", message = "Choisissez une période valide.")
    private String periode = "toutes";
    @AssertTrue(message = "La borne de début doit précéder la borne de fin dans chaque intervalle.")
    public boolean isIntervallesCoherents() {
        return (debutMin == null || debutMax == null || !debutMin.isAfter(debutMax))
            && (finMin == null || finMax == null || !finMin.isAfter(finMax));
    }
}
