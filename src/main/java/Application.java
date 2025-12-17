
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

    @ManyToOne
    @JoinColumn(name = "offer_id")
    private JobOffer offer;

    private Double matchingScore; // Score calculé et stocké (ex: 85.5)
    
    private String status; // PENDING, ACCEPTED, REJECTED
    
    private LocalDateTime dateCandidature;
    
    private boolean isVisible;
    
    @PrePersist
    protected void onCreate() {
        dateCandidature = LocalDateTime.now();
        if (status == null) status = "PENDING";
        isVisible = false;
    }

    // Getters et Setters
    public void setId(Long id) { this.id= id; }
    public Long getId() { return id; }
    public void setCandidate(Candidate c) { this.candidate = c; }
    public Candidate getCandidate() { return candidate; }
    public void setOffer(JobOffer o) { this.offer = o; }
    public JobOffer getOffer() { return offer; }
    public void setMatchingScore(Double s) { this.matchingScore = s; }
    public Double getMatchingScore() { return matchingScore; }
    public void setStatus(String status) { this.status = status; }
    public String getStatus() { return status; }
    public void setDateCandidature(LocalDateTime dateCandidature) {
    	this.dateCandidature = dateCandidature;
    }
    public LocalDateTime getDateCandidature() {
    	return dateCandidature;
    }
    public void setIsVisible(boolean isVisible) {
    	this.isVisible = isVisible;
    }
    public boolean getIsVisible() {
    	return isVisible;
    }
}
