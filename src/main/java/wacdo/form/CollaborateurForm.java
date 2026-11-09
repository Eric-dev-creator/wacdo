package wacdo.form;

import java.time.LocalDate;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CollaborateurForm {
    @NotBlank(message = "Le nom est obligatoire.") @Size(max = 255)
    private String nom;
    @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 255)
    private String prenom;
    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "L'email doit être valide.") @Size(max = 255)
    private String email;
    @NotNull(message = "La date de première embauche est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate datePremiereEmbauche;
}
