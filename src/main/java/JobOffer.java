
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;
import java.time.LocalDateTime;
@Entity
@Table(name = "job_offers")
public class JobOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private String typeContrat; // CDI, CDD, Freelance
    private String lieu;
    private String salaire;
    private LocalDateTime dateCreation;
    
    @ManyToOne
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    // Compétences requises pour calculer le Matching Score
    @ElementCollection
    private List<String> requiredSkills; 
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() { 
    	return id; 
    }
    public void setId(Long id) { 
    	this.id = id; 
    }
    public String getTitre() { 
    	return titre; 
    }
    public void setTitre(String titre) { 
    	this.titre = titre; 
    }
    public String getDescription() { 
    	return description; 
    }
    public void setDescription(String description) { 
    	this.description = description; 
    }
    public String getTypeContrat() { 
    	return typeContrat; 
    }
    public void setTypeContrat(String typeContrat) { 
    	this.typeContrat = typeContrat; 
    }
    public String getLieu() { 
    	return lieu; 
    }
    public void setLieu(String lieu) { 
    	this.lieu = lieu; 
    }
    public String getSalaire() { 
    	return salaire; 
    }
    public void setSalaire(String salaire) { 
    	this.salaire = salaire;
    }
    public Entreprise getEntreprise() { 
    	return entreprise; 
    }
    public void setEntreprise(Entreprise entreprise) { 
    	this.entreprise = entreprise; 
    }
    public List<String> getRequiredSkills() { 
    	return requiredSkills;
    }
    public void setRequiredSkills(List<String> requiredSkills) { 
    	this.requiredSkills = requiredSkills;
    } 
    public void setDateCreation(LocalDateTime dateCreation) {
    	this.dateCreation = dateCreation;
    }
    public LocalDateTime getDateCreation() {
    	return dateCreation;
    }
}