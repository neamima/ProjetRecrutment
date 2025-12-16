import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;
    
    private boolean isRead = false; // Pour savoir si lue ou non
    
    private LocalDateTime dateCreation;

    @ManyToOne
    @JoinColumn(name = "user_id") // Le destinataire (Candidat)
    private User recipient;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    // Constructeur utilitaire
    public Notification() {}
    public Notification(User recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    // Getters et Setters (Générez-les tous)
    public String getMessage() { return message; }
    public boolean isRead() { return isRead; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setRead(boolean read) { isRead = read; }
    // ...
}