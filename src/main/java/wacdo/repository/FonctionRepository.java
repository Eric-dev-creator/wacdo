package wacdo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wacdo.entity.Fonction;

public interface FonctionRepository extends JpaRepository<Fonction, Long> {
}
