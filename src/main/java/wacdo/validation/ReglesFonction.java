package wacdo.validation;

// Source unique de la limite : modifier cette valeur, puis recompiler et redémarrer.
// Elle sert au formulaire, à l'entité, au mapping SQL et au champ HTML.
public final class ReglesFonction {
    public static final int INTITULE_MAX = 100;
    public static final String INTITULE_OBLIGATOIRE = "L'intitulé est obligatoire.";

    // {max} sera remplacé par la valeur de @Size par le moteur de validation.
    public static final String INTITULE_TROP_LONG =
        "L'intitulé ne doit pas dépasser {max} caractères.";

    private ReglesFonction() {}

    // Même nettoyage quel que soit le point d'entrée (formulaire ou appel du service).
    public static String normaliserIntitule(String intitule) {
        return intitule == null ? null : intitule.strip();
    }
}
