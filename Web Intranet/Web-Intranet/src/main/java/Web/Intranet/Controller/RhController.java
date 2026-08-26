package Web.Intranet.Controller;

import Web.Intranet.model.AutorisationAbscence;
import Web.Intranet.model.DemandeConge;
import Web.Intranet.model.SoldeConge;
import Web.Intranet.model.Utilisateur;
import Web.Intranet.repository.AutorisationAbsenceRepository;
import Web.Intranet.repository.DemandeCongeRepository;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.text.html.parser.Element;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import Web.Intranet.model.SoldeConge;
import Web.Intranet.repository.SoldeCongeRepository;
import Web.Intranet.repository.UtilisateurRepository;
import Web.Intranet.service.EmailService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;



@Controller
@RequestMapping("/rh")
public class RhController {

    private final Web.Intranet.repository.AutorisationAbsenceRepository autorisationAbsenceRepository;
    private final Web.Intranet.repository.UtilisateurRepository utilisateurRepository;
    private final Web.Intranet.service.EmailService emailService;
    private final Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository;
    private final DemandeCongeRepository demandeCongeRepository;

    public RhController(DemandeCongeRepository demandeCongeRepository, Web.Intranet.repository.SoldeCongeRepository soldeCongeRepository, UtilisateurRepository utilisateurRepository,EmailService emailService, Web.Intranet.repository.AutorisationAbsenceRepository autorisationAbsenceRepository) {
        this.demandeCongeRepository = demandeCongeRepository;
        this.soldeCongeRepository = soldeCongeRepository;
        this.emailService = emailService;
        this.utilisateurRepository = utilisateurRepository;
        this.autorisationAbsenceRepository = autorisationAbsenceRepository;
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


    @GetMapping("/tableau-de-bord")
    public String tableauDeBord(Model model) {
        List<Utilisateur> collaborateurs = utilisateurRepository.findAll();
        model.addAttribute("collaborateurs", collaborateurs);

        List<DemandeConge> toutesDemandes = demandeCongeRepository.findAll();
        model.addAttribute("demandesEnCours",
            toutesDemandes.stream()
                .filter(d -> d.getStatu().equals("en_attente"))
                .collect(Collectors.toList()));

        return "rh/tableau-de-bord";
    }

    @GetMapping("/export/csv")
    public void exporterCSV(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv ; charset = UTF-8");
        response.setHeader("content-Disposition", "attachment; filename = conges_export.csv");

        PrintWriter writer = response.getWriter();
        writer.println("Nom;Prenom;Email;Type;Date debut;Date fin;Jours;Statut");

        List<DemandeConge> toutes = demandeCongeRepository.findAll();
        for(DemandeConge d:toutes){
            writer.println(
                d.getUtilisateur().getNom() + ";"+
                d.getUtilisateur().getPrenom() + ";"+
                d.getUtilisateur().getEmail() + ";"+
                d.getTypee() + ";"+
                d.getDateDebut() + ";"+
                d.getDateFin() + ";"+
                d.getNbrjours() + ";"+
                d.getStatu()
            );
        }
        writer.flush();
    }

    @GetMapping("/export/pdf")
    public void exporterPDF(HttpServletResponse response) throws IOException,DocumentException{
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; flilename=conges_export.pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font tilleFont = new Font(Font.FontFamily.HELVETICA , 18, Font.BOLD, new BaseColor(192, 57,43));
        Paragraph title = new Paragraph("Flexos Tunisie - Export des Conges", tilleFont);
        title.setAlignment(1);
        title.setSpacingAfter(20);
        document.add(title);
        PdfPTable table = new PdfPTable(7);
    table.setWidthPercentage(100);

    Font headerFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
    String[] headers = {"Nom", "Email", "Type", "Début", "Fin", "Jours", "Statut"};
    for (String h : headers) {
        table.addCell(new Phrase(h, headerFont));
    }

    Font cellFont = new Font(Font.FontFamily.HELVETICA, 9);
    List<DemandeConge> toutes = demandeCongeRepository.findAll();
    for (DemandeConge d : toutes) {
        table.addCell(new Phrase(d.getUtilisateur().getNom() + " " + d.getUtilisateur().getPrenom(), cellFont));
        table.addCell(new Phrase(d.getUtilisateur().getEmail(), cellFont));
        table.addCell(new Phrase(d.getTypee(), cellFont));
        table.addCell(new Phrase(String.valueOf(d.getDateDebut()), cellFont));
        table.addCell(new Phrase(String.valueOf(d.getDateFin()), cellFont));
        table.addCell(new Phrase(String.valueOf(d.getNbrjours()), cellFont));
        table.addCell(new Phrase(d.getStatu(), cellFont));
    }

    document.add(table);
    document.close();
    }

    @GetMapping("/absences-en-attente")
    public String absenceEnAttente(Model model){
        model.addAttribute("absences", autorisationAbsenceRepository.findByStatu("en_attente"));
        return "rh/absences-en-attente";
    }

    @PostMapping("/absences/{id}/valider")
    public String validerAbsence(@PathVariable Long id){
        AutorisationAbscence a = autorisationAbsenceRepository.findById(id).orElseThrow(()-> new RuntimeException("Demande Introuvable"));
        a.setStatu("validee");
        autorisationAbsenceRepository.save(a);

        emailService.envoyerEmail(a.getUtilisateur().getEmail(), "Autorisation d'absence valide", "Bonjour"+a.getUtilisateur().getNom()+"/n/nVotre demande d'absence du"+a.getDateAbscence()+"("+a.getHeureDebut()+"-"+a.getHeureFin()+") a ete Valider");
        return "redirect:/rh/absences-en-attente";
    }

    @PostMapping("/absences/{id}/refuser")
    public String refuserAbsence(@PathVariable Long id, @RequestParam String cmnt){
        AutorisationAbscence a = autorisationAbsenceRepository.findById(id).orElseThrow(()-> new RuntimeException("Demande Introuvable"));
        a.setStatu("refusee");
        a.setCmnt(cmnt);
        autorisationAbsenceRepository.save(a);

        emailService.envoyerEmail(a.getUtilisateur().getEmail(), "Autorisation d'absence refuse", "Bonjour"+a.getUtilisateur().getNom()+"/n/nVotre demande d'absence du"+a.getDateAbscence()+"("+a.getHeureDebut()+"-"+a.getHeureFin()+") a ete Refusee");
        return "redirect:/rh/absences-en-attente";
    }
}
