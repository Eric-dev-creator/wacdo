package wacdo.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import wacdo.validation.ReglesEmail;

@Entity
@Table(name = "collaborateurs")
@Getter
@Setter
@NoArgsConstructor
public class Collaborateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotBlank @Size(max = 255)
    private String nom;
    @NotBlank @Size(max = 255)
    private String prenom;
    @NotBlank @Email(regexp = ReglesEmail.FORMAT, message = ReglesEmail.MESSAGE) @Size(max = 255)
    private String email;
    @NotNull
    private LocalDate datePremiereEmbauche;

    // Seuls les administrateurs se connectent ; le mot de passe est un hash BCrypt.
    private boolean administrateur;
    private String motDePasse;

    // Pas de suppression en cascade : l'historique doit être conservé.
    @OneToMany(mappedBy = "collaborateur")
    @Setter(AccessLevel.NONE)
    private List<Affectation> affectations = new ArrayList<>();
}
