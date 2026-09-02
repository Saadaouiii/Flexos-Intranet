package Web.Intranet.Controller;

import Web.Intranet.model.Intervention;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.InterventionRepository;
import Web.Intranet.repository.UtilisateurRepository;

import org.springframework.cglib.core.Local;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.ResponseBody;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/planning")
public class InterventionController {
    private final Web.Intranet.service.EmailService emailService;
    private final InterventionRepository interventionRepository;
    private final UtilisateurRepository utilisateurRepository;
    

    public InterventionController(InterventionRepository interventionRepository , UtilisateurRepository utilisateurRepository, Web.Intranet.service.EmailService emailService){
        this.interventionRepository = interventionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.emailService = emailService;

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

        emailService.envoyerEmail(u.getEmail(), "Nouvelle Intervention", "Bonjour "+ u.getNom()+"/n/nUne intervention chez "+ client + "a ete planifiee le "+ d);
        return "redirect:/planning";
        

    }

    @GetMapping
    public String monPlanning( Model model, Authentication authentication, @RequestParam(required = false) String statu, @RequestParam(required = false) String client, @RequestParam(required = false) String typeIntervention, @RequestParam(required = false) String dateDebut, @RequestParam(required = false) String dateFin ){
        List<Intervention> interventions = interventionRepository.findByUtilisateurEmail(authentication.getName());
        if(statu != null && !statu.isEmpty()){
            interventions = interventions.stream().filter(i -> i.getStatu().equals(statu)).collect(Collectors.toList());
        }

        if(client != null && !client.isEmpty()){
            interventions = interventions.stream().filter(i -> i.getClient()!=null && i.getClient().toLowerCase().contains(client.toLowerCase())).collect(Collectors.toList());

        }

        if (typeIntervention != null && !typeIntervention.isEmpty()) {
            interventions = interventions.stream().filter( i -> i.getClient() != null && i.getType().equals(typeIntervention)).collect(Collectors.toList());
        }

        if(dateDebut != null && !dateDebut.isEmpty()){
            LocalDate debut = LocalDate.parse(dateDebut);
            interventions = interventions.stream().filter(i -> !i.getDateIntervention().isBefore(debut)).collect(Collectors.toList());
        }

        if(dateFin != null && !dateFin.isEmpty()){
            LocalDate fin = LocalDate.parse(dateFin);
            interventions = interventions.stream().filter(i -> !i.getDateIntervention().isAfter(fin)).collect(Collectors.toList());
        }
        
        model.addAttribute("interventions", interventions);
        model.addAttribute("filtreStatut", statu);
        model.addAttribute("filtreClient", client);
        model.addAttribute("filtreType", typeIntervention);
        model.addAttribute("filterDateDebut", dateDebut);
        model.addAttribute("filtreDateFin", dateFin);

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

    @GetMapping("/{id}/modifier")
    public String showModifierForm(@PathVariable Long id, Model model){
        Intervention intervention = interventionRepository.findById(id).orElseThrow(() -> new RuntimeException("Intervention introuvbable"));
        model.addAttribute("intervention", intervention);
        return "planning/intervention-modifier-form";
    }
    

    @PostMapping("/{id}/modifier")
    public String modifierIntervention(@PathVariable Long id , @RequestParam String client, @RequestParam String lieu, @RequestParam String date, @RequestParam String creneau, @RequestParam String type, @RequestParam (required= false) String description, Model model){
        Intervention intervention = interventionRepository.findById(id).orElseThrow(() -> new RuntimeException("INtervention Introuvable"));
        LocalDate d = LocalDate.parse(date);

        List<Intervention> existantes = interventionRepository.findByUtilisateurEmailAndDateIntervention(intervention.getUtilisateur().getEmail(), d);
        boolean conflit = existantes.stream().anyMatch(i -> !i.getId().equals(id) && i.getCreneau() != null && i.getCreneau().equals(creneau));
        
        if(conflit){
            model.addAttribute("errorMessage", "Conflit d'agenda : un creneau existe deja");
            model.addAttribute("intervention", intervention);
            return "planning/intervention-modifier-form";
        }

        intervention.setClient(client);
        intervention.setLieu(lieu);
        intervention.setDateIntervention(d);
        intervention.setCreneau(creneau);
        intervention.setType(type);
        intervention.setDescript(description);

        interventionRepository.save(intervention);

        emailService.envoyerEmail(intervention.getUtilisateur().getEmail(), "intervention modifie", "bonjour "+intervention.getUtilisateur().getNom() + ",/n/nVotre intervention chez" + client + "le" + d + "a ete modifiee");
        return "redirect:/planning";
    }

    @PostMapping("/{id}/annuler")
    public String annulerIntervention(@PathVariable Long id){
        Intervention intervention = interventionRepository.findById(id).orElseThrow(() -> new RuntimeException("Intervention introuvable"));

        intervention.setStatu("annule");
        interventionRepository.save(intervention);

        emailService.envoyerEmail(intervention.getUtilisateur().getEmail(), "Interventnion annulee", "Bonjour" + intervention.getUtilisateur().getNom() + "/n/nVotre intervention de chez " + intervention.getClient() + " le "+ intervention.getDateIntervention()+ " a ete annulee" );
        return "redirect:/planning";
    }   

    @GetMapping("/api/events")
    @ResponseBody
    public List <Map<String, Object>> getEvents(Authentication authentication){
        List<Intervention> interventions = interventionRepository.findByUtilisateurEmail(authentication.getName());
        return interventions.stream().map(i -> {Map<String, Object> event = new HashMap<>(); event.put("id", i.getId()); event.put("tiitle", i.getClient() + "-"+ i.getType()); event.put("start", i.getDateIntervention().toString());
            String couleur;
            switch (i.getStatu()) {
                case "fiche_completee":
                    couleur = "#085041";
                    break;
                case "annulee" : 
                    couleur ="#993c1d";
                    break;
            
                default:
                    couleur = "#c0392b";
                    break;
            }
            event.put("couleur", couleur);
            return event;
        }).collect(Collectors.toList());
    }

    @GetMapping("/calendrier")
    public String calendrier(){
        return "planning/calendrier";
        
    }


}

