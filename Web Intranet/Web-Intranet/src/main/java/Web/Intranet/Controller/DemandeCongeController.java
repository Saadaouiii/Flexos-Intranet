package Web.Intranet.Controller;

import Web.Intranet.model.DemandeConge;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.DemandeCongeRepository;
import Web.Intranet.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletResponse;
import Web.Intranet.repository.SoldeCongeRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.itextpdf.text.pdf.PdfStructTreeController.returnType;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.io.IOException;
import jakarta.servlet.http.HttpServletResponse;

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
            @RequestParam(required = false) MultipartFile pieceJustificative,
            Authentication authentication)throws IOException {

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
        
        if(pieceJustificative != null && ! pieceJustificative.isEmpty()){
            String nomFichier = UUID.randomUUID()+"_"+pieceJustificative.getOriginalFilename();
            Path dossier = Paths.get("upload/justificatifs");
            Files.createDirectories(dossier);
            Path chemin = dossier.resolve(nomFichier);
            pieceJustificative.transferTo(chemin);
            d.setPieceJustificative(nomFichier);

        }

        demandeCongeRepository.save(d);
        emailService.envoyerEmail("rh@flexos.tn", "Nouvelle demande de conge ", "une nouvelle demande de conge de "+ u.getNom() +" "+ u.getPrenom()+"est en attente de traitemen");
        

        return "redirect:/conges/mes-demandes";
    }


    @GetMapping("/mes-demandes")
    public String mesDemandes(Model model, Authentication authentication, @RequestParam(required = false) String statu, @RequestParam(required = false) String typee, @RequestParam(required = false) String dateDebut, @RequestParam(required = false) String dateFin){
        List<DemandeConge> demandes = demandeCongeRepository.findByUtilisateurEmail(authentication.getName());

        if(statu!=null && !statu.isEmpty()){
            demandes = demandes.stream().filter(d ->d.getStatu().equals(statu)).collect(Collectors.toList());
        }
        if(typee != null && !typee.isEmpty()){
            demandes = demandes.stream().filter(d ->d.getStatu().equals(statu)).collect(Collectors.toList());

        }
        if(dateFin != null && !dateFin.isEmpty()){
            LocalDate fin = LocalDate.parse(dateFin);
            demandes = demandes.stream().filter(d -> !d.getDateFin().isAfter(fin)).collect(Collectors.toList());
        }
        if (dateDebut != null && !dateDebut.isEmpty()) {
        LocalDate debut = LocalDate.parse(dateDebut);
        demandes = demandes.stream()
            .filter(d -> !d.getDateDebut().isBefore(debut))
            .collect(Collectors.toList());
        }

        model.addAttribute("demandes", demandes);
        model.addAttribute("solde", soldeCongeRepository.findByUtilisateurEmail(authentication.getName()).orElse(null));
        model.addAttribute("filterStatu", statu);
        model.addAttribute("filerStatu", statu);
        model.addAttribute("filterDateDebut", dateDebut);
        model.addAttribute("filterDateFin", dateFin);

        return "conges/mes-demandes";

    }
    @GetMapping("/justificatif/{filename}")
    public void telechargerJustificatif(@PathVariable String filename, HttpServletResponse response) throws IOException{
        Path fichier = Paths.get("uploads/justificatifs").resolve(filename);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename = "+ filename);
        Files.copy(fichier, response.getOutputStream());
    }

    @GetMapping("/calendrier")
    public String calendrierEquipe(Model model){
        List<DemandeConge> congesValides = demandeCongeRepository.findAll().stream().filter(d-> d.getStatu().equals("validee")).collect(Collectors.toList());
        model.addAttribute("conges", congesValides);
        return "conges/calendrier-equipe";
        
    }
}