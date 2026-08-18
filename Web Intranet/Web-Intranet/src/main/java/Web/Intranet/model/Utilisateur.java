package Web.Intranet.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String matricule;
    private String nom;
    private String prenom;
    private String fonction;
    private String email;

    @Column(name = "mot_de_passe") private String motDePasse ;
    @Transient
     private String ConfirmMotDePasse;

    private String statu;
    @Column(name = "dateEntree") private String dateEntree ;
    
    
    @ManyToOne
    @JoinColumn(name = "responsable_id")
    private Utilisateur responasable;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name ="utilisateur_role" , joinColumns = @JoinColumn(name = "utilisateur_id"), inverseJoinColumns  = @JoinColumn( name="role_id")
    )private Set<Role> roles;

    @OneToOne(mappedBy = "utilisateur")
    private SoldeConge soldeConge;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getConfitmMotDePasse() {
        return ConfirmMotDePasse;
    }

    public void setConfirmMotDePasse(String ConfirmMotDePasse) {
        this.ConfirmMotDePasse = ConfirmMotDePasse;
    }



    public String getStatu() {
        return statu;
    }

    public void setStatu(String statu) {
        this.statu = statu;
    }

    public String getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(String dateEntree) {
        this.dateEntree = dateEntree;
    }

    public Utilisateur getResponasable() {
        return responasable;
    }

    public void setResponasable(Utilisateur responasable) {
        this.responasable = responasable;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    
    public SoldeConge getSoldeConge() { 
        return soldeConge; 
    }
    public void setSoldeConge(SoldeConge soldeConge) { 
        this.soldeConge = soldeConge; 
    }




    
}
