package wacdo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import wacdo.validation.ReglesFonction;

// Objet de formulaire (DTO) : il contient uniquement ce que le navigateur peut fournir.
// Ce n'est pas une entité JPA : aucun identifiant de base ne peut être renseigné ici.
public class FonctionForm {
    @NotBlank(message = ReglesFonction.INTITULE_OBLIGATOIRE)
    @Size(max = ReglesFonction.INTITULE_MAX, message = ReglesFonction.INTITULE_TROP_LONG)
    private String intitule;

    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) {
        this.intitule = ReglesFonction.normaliserIntitule(intitule);
    }
}
