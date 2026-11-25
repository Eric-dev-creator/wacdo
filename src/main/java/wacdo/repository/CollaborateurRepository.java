package wacdo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wacdo.entity.Collaborateur;

public interface CollaborateurRepository extends JpaRepository<Collaborateur, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Collaborateur> {
    java.util.List<Collaborateur> findByEmailIgnoreCase(String email);
    boolean existsByAdministrateurTrue();
}
