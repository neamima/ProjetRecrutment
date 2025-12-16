import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "candidate_documents")
public class CandidateDocument implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] fileData;

    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

    // Constructeurs
    public CandidateDocument() {}
    
    public CandidateDocument(String fileName, byte[] fileData, Candidate candidate) {
        this.fileName = fileName;
        this.fileData = fileData;
        this.candidate = candidate;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }
    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }
}