package Web.Intranet.Controller;

import Web.Intranet.model.Intervention;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.InterventionRepository;
import Web.Intranet.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/planning")
public class InterventionController {
    private final InterventionRepository interventionRepository;
    private final UtilisateurRepository utilisateurRepository;
    

    public InterventionController(InterventionRepository interventionRepository , UtilisateurRepository utilisateurRepository){
        this.interventionRepository = interventionRepository;
        this.utilisateurRepository = utilisateurRepository;

    }
    @GetMapping("/nouvelle")
    public String showForm(){
        return "planning/intervention-form" ; 
    }

    @PostMapping
    public String creerIntervention(@RequestParam String client, @RequestParam String  lieu, @RequestParam String  date, @RequestParam String  creneau, @RequestParam String  type, @RequestParam(required = false ) String description,
    Model model, Authentication authentication
    ){
        Utilisateur u = utilisateurRepository.findByEmail(authentication.getName()).orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        LocalDate d = LocalDate.parse(date);

        List<Intervention> existantes = interventionRepository.findByUtilisateurEmailAndDateIntervention(authentication.getName(), d);
        boolean conflit = existantes.stream().anyMatch(i -> i.getCreneau() != null && i.getCreneau().equals(creneau));

        if(conflit){
            model.addAttribute("errorMessage", "Conflit d'agenda : un creanau existe deja.");
            return"planning/intervention-form";
        }

        Intervention i = new Intervention();
        i.setUtilisateur(u);
        i.setClient(client);
        i.setLieu(lieu);
        i.setDateIntervention(d);
        i.setCreneau(creneau);
        i.setDescript(description);
        i.setType(type);
        i.setStatu("planifiee");

        interventionRepository.save(i);
        System.out.println("DEBUG - Intervention sauvegardée, ID: " + i.getId());
        return "redirect:/planning";
        

    }

    @GetMapping
    public String monPlanning( Model model, Authentication authentication){
        model.addAttribute("interventions",
    interventionRepository.findByUtilisateurEmail(authentication.getName()));
        return "planning/mon-planning";
    }

    @GetMapping("/consolide")
    public String vueConsolide(Model model, @RequestParam(required = false) String intervenant, @RequestParam(required = false) String statu, @RequestParam(required = false) String typeIntervention){
        List<Intervention> interventions = interventionRepository.findAll();
        if(intervenant != null && !intervenant.isEmpty()){
            interventions = interventions.stream().filter(i -> i.getUtilisateur().getEmail().equals(intervenant)).collect(Collectors.toList());


        }

        if(typeIntervention != null && !typeIntervention.isEmpty()){
            interventions = interventions.stream().filter(i -> i.getType() != null && i.getType().equals(typeIntervention)).collect(Collectors.toList());
        }

        model.addAttribute("interventions", interventions);
        model.addAttribute("intervenants", utilisateurRepository.findAll());
        model.addAttribute("filterIntervenant",intervenant);
        model.addAttribute("filterStatu", statu);
        model.addAttribute("fileterType", typeIntervention);

        return "planning/vue-consolidee";
    }
    
}
