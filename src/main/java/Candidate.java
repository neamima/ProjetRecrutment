
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;


@Entity
@Table(name = "candidates")
@PrimaryKeyJoinColumn(name = "user_id") // Clé étrangère vers User
public class Candidate extends User {

    private String nom;
    private String prenom;
    private String titreProfil; // ex: "Développeur Java Senior"
    
    @Lob // Indique que c'est un grand objet binaire (BLOB)
    @Column(columnDefinition = "LONGBLOB") // Spécifique MySQL pour stocker jusqu'à 4GB
    private byte[] cvData; 
    
    private String cvFileName; // Pour garder le nom original (ex: "CV_Jean.pdf")
    // Liste de compétences pour le Matching Score
    @ElementCollection
    @CollectionTable(name = "candidate_skills", joinColumns = @JoinColumn(name = "candidate_id"))
    @Column(name = "skill")
    private List<String> skills; 

    // Getters et Setters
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

    public String getTitreProfil() {
        return titreProfil;
    }

    public void setTitreProfil(String titreProfil) {
        this.titreProfil = titreProfil;
    }

    public byte[] getCvData() { 
    	return cvData; 
    }
    public void setCvData(byte[] cvData) { 
    	this.cvData = cvData; 
    }
    
    public String getCvFileName() { 
    	return cvFileName; 
    }
    public void setCvFileName(String cvFileName) { 
    	this.cvFileName = cvFileName; 
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}