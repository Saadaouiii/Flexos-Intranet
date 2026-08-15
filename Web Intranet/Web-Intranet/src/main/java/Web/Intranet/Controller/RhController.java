package Web.Intranet.Controller;

import Web.Intranet.model.DemandeConge;
import Web.Intranet.model.SoldeConge;
import Web.Intranet.repository.DemandeCongeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import Web.Intranet.model.SoldeConge;
import Web.Intranet.repository.SoldeCongeRepository;
import Web.Intranet.service.EmailService;

@Controller
@RequestMapping("/rh")
public class RhController {

    private final Web.Intranet.service.EmailService emailService;
    private final Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository;
    private final DemandeCongeRepository demandeCongeRepository;

    public RhController(DemandeCongeRepository demandeCongeRepository, Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository, EmailService emailService) {
        this.demandeCongeRepository = demandeCongeRepository;
        this.soldeCongeRepository = soldeCongeRepository;
        this.emailService = emailService;
    }

    @GetMapping("/en-attente")
    public String demandesEnAttente(Model model) {
        model.addAttribute("demandes",
            demandeCongeRepository.findByStatu("en_attente"));
        return "rh/demandes-en-attente";
    }

    @PostMapping("/{id}/valider")
    public String validerDemande(@PathVariable Long id) {
        DemandeConge d = demandeCongeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));
        d.setStatu("validee");
        demandeCongeRepository.save(d);

        SoldeConge solde = soldeCongeRepository.findByUtilisateurEmail(d.getUtilisateur().getEmail())
        .orElseThrow(() -> new RuntimeException("Solde introuvable"));
        solde.setSoldePris(solde.getSoldePris()+d.getNbrjours());
        solde.setSoldeRestant(solde.getSoldeAcquis()-solde.getSoldePris());
        soldeCongeRepository.save(solde);

        emailService.envoyerEmail(d.getUtilisateur().getEmail(), "Demande de conge validee", "Bonjour"+d.getUtilisateur().getNom()+",/n/nVotre demande de cinge du"+d.getDateDebut()+" au "+d.getDateFin()+"a ete valider");
        
        return "redirect:/rh/en-attente";
    }

    @PostMapping("/{id}/refuser")
    public String refuserDemande(@PathVariable Long id,
                                  @RequestParam String cmnt) {
        DemandeConge d = demandeCongeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));
        d.setStatu("refusee");
        d.setCmnt(cmnt);
        demandeCongeRepository.save(d);

        emailService.envoyerEmail(d.getUtilisateur().getEmail(), "Demande de conge refuser", "Bonjour"+d.getUtilisateur().getNom()+",/n/nVotre demande de conge de "+d.getDateDebut()+" au "+d.getDateDebut()+"a ete refuse /nMotif : "+cmnt);

        return "redirect:/rh/en-attente";
    }
}