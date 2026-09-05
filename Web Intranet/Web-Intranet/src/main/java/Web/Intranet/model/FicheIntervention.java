package Web.Intranet.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "fiche_intervention")
public class FicheIntervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "intervention_id")
    private Intervention intervention;

    @Column(name = "date_reelle")
    private LocalDate dateReelle;

    @Column(name = "description_travaux")
    private String descriptionTravaux;

    private String materiel;

    @Column(name = "signature_intervenant")
    private String signatureIntervenant;

    @Column(name = "signature_client")
    private String signatureClient;

    @Column (name = "statu")
    private  String statu;

    public Long getId() { return id; }
    public Intervention getIntervention() { return intervention; }
    public void setIntervention(Intervention intervention) { this.intervention = intervention; }
    public LocalDate getDateReelle() { return dateReelle; }
    public void setDateReelle(LocalDate dateReelle) { this.dateReelle = dateReelle; }
    public String getDescriptionTravaux() { return descriptionTravaux; }
    public void setDescriptionTravaux(String d) { this.descriptionTravaux = d; }
    public String getMateriel() { return materiel; }
    public void setMateriel(String materiel) { this.materiel = materiel; }
    public String getSignatureIntervenant() { return signatureIntervenant; }
    public void setSignatureIntervenant(String s) { this.signatureIntervenant = s; }
    public String getSignatureClient() { return signatureClient; }
    public void setSignatureClient(String s) { this.signatureClient = s; }
    public String getStatu() {return statu;}
    public void  setStatu(String statu){this.statu = statu;}
}