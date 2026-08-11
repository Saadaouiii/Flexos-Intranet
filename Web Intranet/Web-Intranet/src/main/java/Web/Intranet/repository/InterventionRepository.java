package Web.Intranet.repository;

import Web.Intranet.model.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {
    List<Intervention> findByUtilisateurEmail(String email);

    List<Intervention> findByUtilisateurEmailAndDateIntervention(String email, LocalDate date);
}