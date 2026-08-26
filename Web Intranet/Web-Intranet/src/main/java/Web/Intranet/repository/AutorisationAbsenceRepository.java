package Web.Intranet.repository;

import Web.Intranet.model.AutorisationAbscence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AutorisationAbsenceRepository extends JpaRepository<AutorisationAbscence, Long> {
    List<AutorisationAbscence> findByUtilisateurEmail(String email);
    List<AutorisationAbscence> findByStatu(String statu);
}