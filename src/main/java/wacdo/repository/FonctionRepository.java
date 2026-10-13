package wacdo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wacdo.entity.Fonction;

// Porte d'accès aux données : Spring Data crée l'implémentation de cette interface.
// Fonction est le type d'objet géré ; Long est le type de sa clé primaire.
// Nous héritons notamment de findAll(), findById(), save() et deleteById().
// JPA/Hibernate traduit ces opérations en requêtes SQL pour MySQL.
public interface FonctionRepository extends JpaRepository<Fonction, Long> {
}
