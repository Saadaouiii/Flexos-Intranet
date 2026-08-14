package Web.Intranet.Controller;

import Web.Intranet.model.FicheIntervention;
import Web.Intranet.model.Intervention;
import Web.Intranet.repository.FicheInterventionRepository;
import Web.Intranet.repository.InterventionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/interventions")
public class FicheInterventionController {

    private final InterventionRepository interventionRepository;
    private final FicheInterventionRepository ficheInterventionRepository;

    public FicheInterventionController(InterventionRepository interventionRepository,
                                        FicheInterventionRepository ficheInterventionRepository) {
        this.interventionRepository = interventionRepository;
        this.ficheInterventionRepository = ficheInterventionRepository;
    }

    @GetMapping("/{id}/fiche")
    public String showForm(@PathVariable Long id, Model model) {
        Intervention intervention = interventionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Intervention introuvable"));
        model.addAttribute("intervention", intervention);
        return "fiche/fiche-form";
    }

    @PostMapping("/{id}/fiche")
    public String enregistrerFiche(@PathVariable Long id,
                                    @RequestParam String descriptionTravaux,
                                    @RequestParam(required = false) String materiel,
                                    @RequestParam String signatureIntervenant,
                                    @RequestParam String signatureClient) {

        Intervention intervention = interventionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Intervention introuvable"));

        FicheIntervention fiche = new FicheIntervention();
        fiche.setIntervention(intervention);
        fiche.setDateReelle(LocalDate.now());
        fiche.setDescriptionTravaux(descriptionTravaux);
        fiche.setMateriel(materiel);
        fiche.setSignatureIntervenant(signatureIntervenant);
        fiche.setSignatureClient(signatureClient);

        ficheInterventionRepository.save(fiche);

        intervention.setStatu("fiche_completee");
        interventionRepository.save(intervention);

        return "redirect:/planning";
    }
}