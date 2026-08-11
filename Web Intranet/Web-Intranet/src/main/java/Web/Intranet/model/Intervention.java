package Web.Intranet.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "intervention")
public class Intervention {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne 
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    private String client;
    private String lieu;

    @Column(name = "date_interv")
    private LocalDate dateIntervention;
    
    private String creneau;
    private String type;
    private String descript;
    private String statu;

    
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
    public String getClient() {
        return client;
    }
    public void setClient(String client) {
        this.client = client;
    }
    public String getLieu() {
        return lieu;
    }
    public void setLieu(String lieu) {
        this.lieu = lieu;
    }
    public LocalDate getDateIntervention() {
        return dateIntervention;
    }
    public void setDateIntervention(LocalDate dateIntervention) {
        this.dateIntervention = dateIntervention;
    }
    public String getCreneau() {
        return creneau;
    }
    public void setCreneau(String creneau) {
        this.creneau = creneau;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getDescript() {
        return descript;
    }
    public void setDescript(String descript) {
        this.descript = descript;
    }
    public String getStatu() {
        return statu;
    }
    public void setStatu(String statu) {
        this.statu = statu;
    }

    
}
