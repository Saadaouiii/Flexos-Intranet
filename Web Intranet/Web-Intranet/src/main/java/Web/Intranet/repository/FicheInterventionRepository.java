package Web.Intranet.repository;

import Web.Intranet.model.FicheIntervention;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FicheInterventionRepository extends JpaRepository<FicheIntervention, Long> {
    Optional<FicheIntervention> findByInterventionId(Long interventionId);
}