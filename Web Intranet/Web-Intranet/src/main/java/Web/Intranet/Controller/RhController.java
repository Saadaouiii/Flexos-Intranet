package Web.Intranet.Controller;

import Web.Intranet.model.DemandeConge;
import Web.Intranet.repository.DemandeCongeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/rh")
public class RhController {

    private final DemandeCongeRepository demandeCongeRepository;

    public RhController(DemandeCongeRepository demandeCongeRepository) {
        this.demandeCongeRepository = demandeCongeRepository;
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