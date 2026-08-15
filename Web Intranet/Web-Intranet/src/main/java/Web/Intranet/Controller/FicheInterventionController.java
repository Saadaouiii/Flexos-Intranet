package Web.Intranet.Controller;

import Web.Intranet.model.FicheIntervention;
import Web.Intranet.model.Intervention;
import Web.Intranet.repository.FicheInterventionRepository;
import Web.Intranet.repository.InterventionRepository;

import com.itextpdf.text.Document;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename = fiche_intervention_"+id+".pdf");

        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, new BaseColor(192, 57, 43));
        Font labelFont = new Font(Font.FontFamily.HELVETICA,18,Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA,11);

        Paragraph title = new Paragraph("Flexos Tunisie - Fiche d'intervention" , titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(24);
        document.add(title);

        addLigne(document, "Client : ", intervention.getClient(),labelFont,valueFont);
        addLigne(document, "Lieu : ", intervention.getLieu(),labelFont,valueFont);
        addLigne(document, "Date d'intervention : ", intervention.getDateIntervention(),labelFont,valueFont);
        addLigne(document, "Type : ", intervention.getType(),labelFont,valueFont);
        addLigne(document, "Date reelle : ", String.valueOf(fiche.getDateReelle()),labelFont,valueFont);  
        
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Description des travaux realisees : ", labelFont));
        document.add(new Paragraph(fiche.getDescriptionTravaux() != null ? fiche.getDescriptionTravaux() : "-",valueFont));

        document.add(new Paragraph(" "));
        addLigne(document, "Materiel Utilise : " , fiche.getMateriel(),labelFont,valueFont);
        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));
        addLigne(document , "Signature intervenant : ", fiche.getSignatureIntervenant(), labelFont, valueFont);
        addLigne(document , "Signature Client : ", fiche.getSignatureClient(), labelFont, valueFont);

        document.close();
    }
}