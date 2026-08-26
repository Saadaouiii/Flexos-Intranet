package Web.Intranet.Controller;

import Web.Intranet.model.AutorisationAbscence;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.AutorisationAbsenceRepository;
import Web.Intranet.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/absences")
public class AutorisationAbscenceController {

    private final Web.Intranet.service.EmailService emailService;
    private final AutorisationAbsenceRepository autorisationAbsenceRepository;
    private final UtilisateurRepository utilisateurRepository;

    public AutorisationAbscenceController(AutorisationAbsenceRepository autorisationAbsenceRepository,
                                          UtilisateurRepository utilisateurRepository, Web.Intranet.service.EmailService emailService) {
        this.autorisationAbsenceRepository = autorisationAbsenceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.emailService = emailService;
    }

    @GetMapping("/demande")
    public String showForm() {
        return "absences/absence-form";
    }

    @PostMapping
    public String soumettreAbsence(@RequestParam String dateAbsence,
                                    @RequestParam String heureDebut,
                                    @RequestParam String heureFin,
                                    @RequestParam(required = false) String motif,
                                    Authentication authentication) {

        Utilisateur u = utilisateurRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        AutorisationAbscence a = new AutorisationAbscence();
        a.setUtilisateur(u);
        a.setDateAbscence(LocalDate.parse(dateAbsence));
        a.setHeureDebut(heureDebut);
        a.setHeureFin(heureFin);
        a.setMotif(motif);
        a.setStatu("en_attente");

        autorisationAbsenceRepository.save(a);
        emailService.envoyerEmail("rh@flexos.tn", "Nouvelle Demande d'autorisation d'absence","une nouvelle demande d'absence de "+u.getNom()+"  "+u.getPrenom()+"("+a.getDateAbscence()+","+a.getHeureDebut()+"-"+a.getHeureFin()+"est en attente de traitement.");
        

        return "redirect:/absences/mes-absences";
    }

    @GetMapping("/mes-absences")
    public String mesAbsences(Model model, Authentication authentication) {
        model.addAttribute("absences",
            autorisationAbsenceRepository.findByUtilisateurEmail(authentication.getName()));
        return "absences/mes-absences";
    }
}