import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "entreprises")
@PrimaryKeyJoinColumn(name = "user_id")
public class Entreprise extends User {

    private String nomEntreprise;
    private String secteurActivite;
    private String description;
    
    @OneToMany(mappedBy = "entreprise", cascade = CascadeType.ALL)
    private List<JobOffer> offers; // Liste des offres publiées

    // Getters et Setters
    public String getNomEntreprise() {
        return nomEntreprise;
    }

    public void setNomEntreprise(String nomEntreprise) {
        this.nomEntreprise = nomEntreprise;
    }

    public String getSecteurActivite() {
        return secteurActivite;
    }

    public void setSecteurActivite(String secteurActivite) {
        this.secteurActivite = secteurActivite;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<JobOffer> getOffers() {
        return offers;
    }

    public void setOffers(List<JobOffer> offers) {
        this.offers = offers;
    }
}