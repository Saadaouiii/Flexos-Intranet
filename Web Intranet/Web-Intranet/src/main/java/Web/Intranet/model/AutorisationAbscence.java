
package Web.Intranet.model;

import jakarta.persistence.*;
import java.time.LocalDate;

import org.springframework.cglib.core.Local;

@Entity
@Table(name = "autorisation_absence")

public class AutorisationAbscence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Column(name = "date_abscence")
    private LocalDate dateAbscence;

    @Column(name = "heure_debut")
    private String heureDebut;

    @Column(name = "heure_fin")
    private String heureFin;

    private String motif;
    private String statu;
    private String cmnt;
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
    public LocalDate getDateAbscence() {
        return dateAbscence;
    }
    public void setDateAbscence(LocalDate dateAbscence) {
        this.dateAbscence = dateAbscence;
    }
    public String getHeureDebut() {
        return heureDebut;
    }
    public void setHeureDebut(String heureDebut) {
        this.heureDebut = heureDebut;
    }
    public String getHeureFin() {
        return heureFin;
    }
    public void setHeureFin(String heureFin) {
        this.heureFin = heureFin;
    }
    public String getMotif() {
        return motif;
    }
    public void setMotif(String motif) {
        this.motif = motif;
    }
    public String getStatu() {
        return statu;
    }
    public void setStatu(String statu) {
        this.statu = statu;
    }
    public String getCmnt() {
        return cmnt;
    }
    public void setCmnt(String cmnt) {
        this.cmnt = cmnt;
    }


    

}
