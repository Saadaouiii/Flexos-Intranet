package Web.Intranet.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String nom;
    public Role (){}
    public Role(String nom ) {this.nom = nom;}
    public Long getId(){return id;}
    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;};
}
