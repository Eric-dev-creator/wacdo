package wacdo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import wacdo.entity.Affectation;

public interface AffectationRepository extends JpaRepository<Affectation, Long> {
    // Charger les trois références ensemble pour afficher les libellés sans N+1.
    @Override
    @EntityGraph(attributePaths = {"collaborateur", "restaurant", "fonction"})
    List<Affectation> findAll();

    @Override
    @EntityGraph(attributePaths = {"collaborateur", "restaurant", "fonction"})
    Optional<Affectation> findById(Long id);
}
