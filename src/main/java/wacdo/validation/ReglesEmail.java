package wacdo.validation;

public final class ReglesEmail {
    // Adresse publique attendue par l'application : utilisateur@domaine.extension.
    // @Email vérifie également les autres règles de syntaxe.
    public static final String FORMAT = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+";
    public static final String MESSAGE = "L'email doit être valide (exemple : nom@domaine.fr).";

    private ReglesEmail() {}
}
