package Web.Intranet.Controller;

import Web.Intranet.model.Role;
import Web.Intranet.model.SoldeConge;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.RoleRepository;
import Web.Intranet.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import Web.Intranet.repository.SoldeCongeRepository;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin/utilisateurs")
public class UtilisateurController {

    private final SoldeCongeRepository soldeCongeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&_#\\-+=])[A-Za-z\\d@$!%*?&_#\\-+=]{8,}$";

    public UtilisateurController(UtilisateurRepository utilisateurRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, SoldeCongeRepository soldeCongeRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.soldeCongeRepository = soldeCongeRepository;
    }

    @GetMapping
    public String listUtilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        return "admin/utilisateurs-liste";
    }

    @GetMapping("/nouveau")
    public String showCreateForm(Model model) {
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/utilisateur-form";
    }

    @PostMapping
    public String createUtilisateur(@RequestParam String nom, 
                                    @RequestParam String prenom, 
                                    @RequestParam String email, 
                                    @RequestParam String matricule, 
                                    @RequestParam String fonction, 
                                    @RequestParam String motDePasse, 
                                    @RequestParam String ConfirmMotDePasse, 
                                    @RequestParam Long roleId, 
                                    RedirectAttributes redirectAttributes) {

        if (utilisateurRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cet email est déjà utilisé.");
            return "redirect:/admin/utilisateurs/nouveau";
        }

        if (!motDePasse.equals(ConfirmMotDePasse)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Les mots de passe ne correspondent pas.");
            return "redirect:/admin/utilisateurs/nouveau";
        }

        if (!motDePasse.matches(PASSWORD_PATTERN)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Le mot de passe ne respecte pas la politique de sécurité.");
            return "redirect:/admin/utilisateurs/nouveau";
        }

        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        u.setMatricule(matricule);
        u.setFonction(fonction);
        u.setStatu("actif");

        u.setMotDePasse(passwordEncoder.encode(motDePasse));

        Role role = roleRepository.findById(roleId).orElseThrow(() -> new RuntimeException("Role introuvable"));
        u.setRoles(Set.of(role));

        utilisateurRepository.save(u);

        SoldeConge solde = new SoldeConge();
        solde.setUtilisateur(u);
        solde.setSoldeAcquis(30);
        solde.setSoldePris(0);
        solde.setSoldeRestant(30);
        soldeCongeRepository.save(solde);

        return "redirect:/admin/utilisateurs";
    }
}