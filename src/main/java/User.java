import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public class User implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role; // ADMIN, CANDIDATE, ENTREPRISE
    
    @Column(columnDefinition = "boolean default false")
    private boolean isActive = false;

    // --- CONSTRUCTEURS ---

    // 1. Constructeur vide (OBLIGATOIRE pour JPA)
    public User() {
    }

    // 2. Constructeur avec paramètres (Utile pour l'inscription)
    public User(String email, String password, Role role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // --- GETTERS ET SETTERS ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
    
    // Optionnel : Une méthode toString() pour faciliter le debug (sans afficher le mot de passe)
    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', role=" + role + "}";
    }
    public boolean getIsActive() { return isActive; }
    public void setIsActive(boolean isActive) { this.isActive = isActive; }
}

// Vous pouvez laisser l'enum ici ou le mettre dans un fichier Role.java séparé
enum Role {
    ADMIN, CANDIDATE, ENTREPRISE
}