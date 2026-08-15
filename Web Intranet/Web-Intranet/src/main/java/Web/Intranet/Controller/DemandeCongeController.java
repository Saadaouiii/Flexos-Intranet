package Web.Intranet.Controller;

import Web.Intranet.model.DemandeConge;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.DemandeCongeRepository;
import Web.Intranet.repository.UtilisateurRepository;
import Web.Intranet.repository.SoldeCongeRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Controller
@RequestMapping("/conges")
public class DemandeCongeController {

    private final Web.Intranet.service.EmailService emailService;
    private final Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository;
    private final DemandeCongeRepository demandeCongeRepository;
    private final UtilisateurRepository utilisateurRepository;

    public DemandeCongeController(
            DemandeCongeRepository demandeCongeRepository,
            UtilisateurRepository utilisateurRepository,
            SoldeCongeRepository soldeCongeRepository, Web.Intranet.service.EmailService emailService) {

        this.demandeCongeRepository = demandeCongeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.soldeCongeRepository = soldeCongeRepository;
        this.emailService = emailService;

    }

    // Afficher le formulaire
    @GetMapping("/demande")
    public String showForm() {
        return "conges/demande-form";
    }

    // Soumettre une demande
    @PostMapping
    public String soumettreDemande(
            @RequestParam String typee,
            @RequestParam String date_deb,
            @RequestParam String date_fin,
            @RequestParam(required = false) String motif,
            Authentication authentication) {

        Utilisateur u = utilisateurRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));

        LocalDate debut = LocalDate.parse(date_deb);
        LocalDate fin = LocalDate.parse(date_fin);

        int jours = (int) ChronoUnit.DAYS.between(debut, fin) + 1;

        DemandeConge d = new DemandeConge();

        d.setUtilisateur(u);
        d.setTypee(typee);
        d.setDateDebut(debut);
        d.setDateFin(fin);
        d.setNbrjours(jours);
        d.setStatu("en_attente");

        demandeCongeRepository.save(d);
        emailService.envoyerEmail("rh@flexos.tn", "Nouvelle demande de conge ", "une nouvelle demande de conge de "+ u.getNom() +" "+ u.getPrenom()+"est en attente de traitemen");
        

        return "redirect:/conges/mes-demandes";
    }

    // Afficher les demandes de l'utilisateur connecté
    @GetMapping("/mes-demandes")
   
    public String mesDemandes(Model model, Authentication authentication) {
        model.addAttribute("demandes", demandeCongeRepository.findByUtilisateurEmail(authentication.getName()));
        model.addAttribute("solde", soldeCongeRepository.findByUtilisateurEmail(authentication.getName()).orElse(null));
        return "conges/mes-demandes";
    }
}