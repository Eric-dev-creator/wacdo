package wacdo.service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import wacdo.entity.*;
import wacdo.form.FiltreAffectation;

public final class CriteresRecherche {
    private CriteresRecherche() {}
    public static boolean vide(String texte) { return texte == null || texte.isBlank(); }
    private static Predicate contient(CriteriaBuilder cb, Expression<String> champ, String texte) {
        // %, _ et le caractère d'échappement sont recherchés littéralement.
        String valeur = texte.strip().toLowerCase(Locale.ROOT).replace("!","!!").replace("%","!%").replace("_","!_");
        return cb.like(cb.lower(champ), "%" + valeur + "%", '!');
    }
    private static Predicate enCours(CriteriaBuilder cb, From<?,Affectation> a, LocalDate date) {
        return cb.and(cb.lessThanOrEqualTo(a.get("debut"),date),
            cb.or(cb.isNull(a.get("fin")),cb.greaterThanOrEqualTo(a.get("fin"),date)));
    }
    public static Specification<Restaurant> restaurants(String nom, String codePostal, String ville) {
        return (r,q,cb) -> {
            var criteres = new ArrayList<Predicate>();
            if (!vide(nom)) criteres.add(contient(cb,r.get("nom"),nom));
            if (!vide(codePostal)) criteres.add(contient(cb,r.get("codePostal"),codePostal));
            if (!vide(ville)) criteres.add(contient(cb,r.get("ville"),ville));
            return cb.and(criteres.toArray(Predicate[]::new));
        };
    }
    public static Specification<Collaborateur> collaborateurs(String nom, String prenom, String email, boolean nonAffectes, LocalDate date) {
        return (c,q,cb) -> {
            var criteres = new ArrayList<Predicate>();
            if (!vide(nom)) criteres.add(contient(cb,c.get("nom"),nom));
            if (!vide(prenom)) criteres.add(contient(cb,c.get("prenom"),prenom));
            if (!vide(email)) criteres.add(contient(cb,c.get("email"),email));
            if (nonAffectes) {
                var sousRequete = q.subquery(Long.class);
                var a = sousRequete.from(Affectation.class);
                sousRequete.select(a.get("id")).where(cb.equal(a.get("collaborateur"),c),enCours(cb,a,date));
                criteres.add(cb.not(cb.exists(sousRequete)));
            }
            return cb.and(criteres.toArray(Predicate[]::new));
        };
    }
    public static Specification<Affectation> affectations(FiltreAffectation f, LocalDate date) {
        return (a,q,cb) -> {
            var criteres = new ArrayList<Predicate>();
            if (f.getRestaurantId()!=null) criteres.add(cb.equal(a.get("restaurant").get("id"),f.getRestaurantId()));
            if (f.getCollaborateurId()!=null) criteres.add(cb.equal(a.get("collaborateur").get("id"),f.getCollaborateurId()));
            if (!vide(f.getPoste())) criteres.add(contient(cb,a.get("fonction").get("intitule"),f.getPoste()));
            if (!vide(f.getVille())) criteres.add(contient(cb,a.get("restaurant").get("ville"),f.getVille()));
            if (!vide(f.getNom())) criteres.add(cb.or(contient(cb,a.get("collaborateur").get("nom"),f.getNom()),
                contient(cb,a.get("collaborateur").get("prenom"),f.getNom())));
            if(f.getDebutMin()!=null) criteres.add(cb.greaterThanOrEqualTo(a.get("debut"),f.getDebutMin()));
            if(f.getDebutMax()!=null) criteres.add(cb.lessThanOrEqualTo(a.get("debut"),f.getDebutMax()));
            if(f.getFinMin()!=null) criteres.add(cb.greaterThanOrEqualTo(a.get("fin"),f.getFinMin()));
            if(f.getFinMax()!=null) criteres.add(cb.lessThanOrEqualTo(a.get("fin"),f.getFinMax()));
            switch(f.getPeriode()) {
                case "encours" -> criteres.add(enCours(cb,a,date));
                case "passees" -> criteres.add(cb.lessThan(a.get("fin"),date));
                case "futures" -> criteres.add(cb.greaterThan(a.get("debut"),date));
            }
            return cb.and(criteres.toArray(Predicate[]::new));
        };
    }
}
