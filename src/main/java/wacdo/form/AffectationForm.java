package wacdo.form;

import java.time.LocalDate;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AffectationForm {
    @NotNull(message = "Choisissez un collaborateur.") @Positive
    private Long collaborateurId;
    @NotNull(message = "Choisissez un restaurant.") @Positive
    private Long restaurantId;
    @NotNull(message = "Choisissez une fonction.") @Positive
    private Long fonctionId;
    @NotNull(message = "La date de début est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate debut;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fin;

    @AssertTrue(message = "La date de fin doit être postérieure ou égale au début.")
    public boolean isDatesCoherentes() {
        return debut == null || fin == null || !fin.isBefore(debut);
    }
}
