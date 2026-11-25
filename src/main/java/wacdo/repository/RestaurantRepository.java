package wacdo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wacdo.entity.Restaurant;

// Accès aux données des restaurants : Spring Data fournit l'implémentation.
// Restaurant est l'entité gérée ; Long est le type de son identifiant.
// Les méthodes findAll(), findById(), save() et deleteById() sont héritées.
public interface RestaurantRepository extends JpaRepository<Restaurant, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Restaurant> {
}
