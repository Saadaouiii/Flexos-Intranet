package Web.Intranet;

import Web.Intranet.repository.UtilisateurRepository;
import Web.Intranet.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataChecker implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;

    public DataChecker(UtilisateurRepository utilisateurRepository, RoleRepository roleRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== VERIFICATION DONNEES ===");
        System.out.println("Roles trouvés : " + roleRepository.findAll());
        System.out.println("Utilisateurs trouvés : " + utilisateurRepository.findAll());
        System.out.println("============================");
    }
}