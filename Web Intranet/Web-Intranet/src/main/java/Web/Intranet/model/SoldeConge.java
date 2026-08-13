package Web.Intranet.model;

import jakarta.persistence.*;

@Entity
@Table(name = "solde_conge")
public class SoldeConge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    private Integer soldeAcquis ; 
    private Integer soldePris;
    private Integer soldeRestant;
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
    public Integer getSoldeAcquis() { 
        return soldeAcquis;
    }
    public void setSoldeAcquis(Integer soldeAcquis) {
        this.soldeAcquis = soldeAcquis;
    }
    public Integer getSoldePris() {
        return soldePris;
    }
    public void setSoldePris(Integer soldePris) {
        this.soldePris = soldePris;
    }
    public Integer getSoldeRestant() {
        return soldeRestant;
    }
    public void setSoldeRestant(Integer soldeRestant) {
        this.soldeRestant = soldeRestant;
    }

    
    
}
