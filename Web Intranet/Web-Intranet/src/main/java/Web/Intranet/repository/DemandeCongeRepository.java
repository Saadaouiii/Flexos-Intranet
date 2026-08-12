package Web.Intranet.repository;

import Web.Intranet.model.DemandeConge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DemandeCongeRepository extends JpaRepository<DemandeConge,Long>{
    List<DemandeConge> findByUtilisateurEmail(String email);
    List<DemandeConge> findByStatu(String statu);

    
}