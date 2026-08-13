package Web.Intranet.repository;

import Web.Intranet.model.SoldeConge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SoldeCongeRepository extends JpaRepository<SoldeConge, Long> {
    Optional<SoldeConge> findByUtilisateurEmail(String email);
}