package Web.Intranet.Controller;

import Web.Intranet.model.FicheIntervention;
import Web.Intranet.model.Intervention;
import Web.Intranet.repository.FicheInterventionRepository;
import Web.Intranet.repository.InterventionRepository;

import org.springframework.cglib.core.Local;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;



import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;

import java.io.ByteArrayOutputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;


@Controller
@RequestMapping("/interventions")
public class FicheInterventionController {
    

    private final Web.Intranet.service.EmailService emailService;
    private final InterventionRepository interventionRepository;
    private final FicheInterventionRepository ficheInterventionRepository;

    public FicheInterventionController(InterventionRepository interventionRepository,
                                        FicheInterventionRepository ficheInterventionRepository, Web.Intranet.service.EmailService emailService) {
        this.interventionRepository = interventionRepository;
        this.ficheInterventionRepository = ficheInterventionRepository;
        this.emailService = emailService;
    }

    @GetMapping("/{id}/fiche")
    public String showForm(@PathVariable Long id, Model model) {
        Intervention intervention = interventionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Intervention introuvable"));

        FicheIntervention brouillon = ficheInterventionRepository.findByInterventionId(id).orElse(null);

        model.addAttribute("intervention", intervention);
        model.addAttribute("fiche",brouillon);

        return "fiche/fiche-form";
    }

    @PostMapping("/{id}/fiche")
    public String enregistrerFiche(@PathVariable Long id,
                                    @RequestParam String descriptionTravaux,
                                    @RequestParam(required = false) String materiel,
                                    @RequestParam String signatureIntervenant,
                                    @RequestParam String signatureClient)throws DocumentException, MessagingException {

        Intervention intervention = interventionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Intervention introuvable"));

        FicheIntervention fiche = new FicheIntervention();
        fiche.setIntervention(intervention);
        fiche.setDateReelle(LocalDate.now());
        fiche.setDescriptionTravaux(descriptionTravaux);
        fiche.setMateriel(materiel);
        fiche.setSignatureIntervenant(signatureIntervenant);
        fiche.setSignatureClient(signatureClient);
        fiche.setStatu("validee");

        ficheInterventionRepository.save(fiche);

        intervention.setStatu("fiche_completee");
        interventionRepository.save(intervention);

        

        byte[] pdfBytes = genererPdfBytes(intervention, fiche);

        emailService.envoyerEmailAvecPiece(intervention.getUtilisateur().getEmail(), 
        "FicheIntervention - " + intervention.getClient() , 
        "Veuillez trouver ci-joint ka fiche d'intervention pour votre visite chez " + intervention.getClient() +".", pdfBytes,
         "fiche_intervention_" +id);
        
        return "redirect:/planning";


    }

    @PostMapping("/{id}/fiche/brouillon")
    public  String enregistrerBrouillon(@PathVariable Long id, @RequestParam (required = false) String descriptionTravaux, @RequestParam (required = false) String materiel, @RequestParam (required = false) String signatureIntervenant, @RequestParam (required = false) String signatureClient){
        Intervention intervention = interventionRepository.findById(id).orElseThrow(() -> new RuntimeException("Intervention introuvable"));

        FicheIntervention fiche = ficheInterventionRepository.findByInterventionId(id).orElse(new FicheIntervention());

        fiche.setIntervention(intervention);
        fiche.setDateReelle(LocalDate.now());
        fiche.setDescriptionTravaux(descriptionTravaux);
        fiche.setMateriel(materiel);
        fiche.setSignatureClient(signatureClient);  
        fiche.setSignatureIntervenant(signatureIntervenant);
        fiche.setStatu("brouillon");

        ficheInterventionRepository.save(fiche);
        return "redirect:/planning";
    }

    private void addLigne(Document document, String label, Object value, Font labelFont, Font valueFont) {
        try {
            Paragraph p = new Paragraph();
            p.add(new Chunk(label, labelFont));
            p.add(new Chunk(value != null ? value.toString() : "", valueFont));
            p.setSpacingAfter(5f);
            document.add(p);
        } catch (Exception e) {
        e.printStackTrace();
        }
    }

    

    
    @GetMapping("/{id}/fiche/pdf")
    public void genererPDF(@PathVariable Long id, HttpServletResponse response)throws IOException, DocumentException {
        Intervention intervention = interventionRepository.findById(id).orElseThrow(() -> new RuntimeException("Intervention introuvable"));
        FicheIntervention fiche = ficheInterventionRepository.findByInterventionId(id).orElseThrow(() -> new RuntimeException("fiche introuvable"));

        byte[] pdfBytes = genererPdfBytes(intervention, fiche);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=fiche_intervention_"+ id +".pdf");
        response.getOutputStream().write(pdfBytes);
        response.getOutputStream().flush();
        
    }

    private byte[] genererPdfBytes(Intervention intervention, FicheIntervention fiche) throws DocumentException{
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, new BaseColor(192, 57, 43));
        Font labelFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);

        Paragraph title = new Paragraph("Flexos Tunisie - Fiche d'intervention", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(24);
        document.add(title);

        addLigne(document, "CLient :", intervention.getClient(), labelFont, valueFont);
        addLigne(document, "Lieu : ", intervention.getLieu(), labelFont, valueFont);
        addLigne(document, "Date d'intervention : ", String.valueOf(intervention.getDateIntervention()), labelFont, valueFont);
        addLigne(document, "type : ", intervention.getType(), labelFont, valueFont);
        addLigne(document, "Date reelle", String.valueOf(fiche.getDateReelle()), labelFont, valueFont);
        
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Description des traveaux realise : ", labelFont));
        document.add(new Paragraph(fiche.getDescriptionTravaux() != null ? fiche.getDescriptionTravaux() : "-", valueFont));

        document.add(new Paragraph(" "));
        addLigne(document, "Materiel utilise : ", fiche.getMateriel(), labelFont, valueFont);

        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));
        addLigne(document, "signature intervenant : ", fiche.getSignatureIntervenant(), labelFont, valueFont);
        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));
        addLigne(document, "Client : ", fiche.getSignatureClient(), labelFont, valueFont);

        document.close();
        return out.toByteArray();


    }

    @GetMapping("/archives")
    public String listeFiches(Model model, Authentication authentication){
        List<FicheIntervention> fiches = ficheInterventionRepository.findAll().stream().filter(f -> f.getIntervention().getUtilisateur().getEmail().equals(authentication.getName())).collect(Collectors.toList());
        model.addAttribute("fiches", fiches);
        return "fiche/archives";
    }
}