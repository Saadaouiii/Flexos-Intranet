package Web.Intranet.Controller;

import Web.Intranet.model.DemandeConge;
import Web.Intranet.model.SoldeConge;
import Web.Intranet.repository.DemandeCongeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import Web.Intranet.model.SoldeConge;
import Web.Intranet.repository.SoldeCongeRepository;

@Controller
@RequestMapping("/rh")
public class RhController {

    private final Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository;
    private final DemandeCongeRepository demandeCongeRepository;

    public RhController(DemandeCongeRepository demandeCongeRepository, Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository) {
        this.demandeCongeRepository = demandeCongeRepository;
        this.soldeCongeRepository = soldeCongeRepository;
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
        return "redirect:/rh/en-attente";
    }
}