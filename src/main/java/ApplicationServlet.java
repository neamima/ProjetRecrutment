import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

@WebServlet(name = "ApplicationServlet", urlPatterns = {"/application/apply"})
public class ApplicationServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() {
        emf = Persistence.createEntityManagerFactory("recrutementPU");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. SÉCURITÉ
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.CANDIDATE) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Long offerId = Long.parseLong(request.getParameter("offerId"));
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // 2. RÉCUPÉRATION DES DONNÉES
            Candidate candidate = em.find(Candidate.class, user.getId());
            JobOffer offer = em.find(JobOffer.class, offerId);

            // Vérifier si déjà postulé (Optionnel mais recommandé)
            // ... (requête count ici)

            // 3. CALCUL DU MATCHING SCORE
            double score = calculateMatchingScore(candidate.getSkills(), offer.getRequiredSkills());

            // 4. CRÉATION DE LA CANDIDATURE
            Application app = new Application();
            app.setCandidate(candidate);
            app.setOffer(offer);
            app.setMatchingScore(score);
            app.setStatus("PENDING");

            em.persist(app);
            em.getTransaction().commit();

            // 5. FEEDBACK
            String message = "Candidature envoyée ! Votre compatibilité est de " + String.format("%.0f", score) + "%";
            response.sendRedirect(request.getContextPath() + "/candidate/offers?msg=" + java.net.URLEncoder.encode(message, "UTF-8"));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/candidate/offers?error=true");
        } finally {
            em.close();
        }
    }

    /**
     * Algorithme de calcul de Matching
     * Compare les compétences du candidat avec celles requises par l'offre.
     */
    private double calculateMatchingScore(List<String> candidateSkills, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return 100.0; // Si aucune compétence requise, tout le monde matche !
        }
        if (candidateSkills == null || candidateSkills.isEmpty()) {
            return 0.0; // Compétences requises mais candidat n'en a aucune
        }

        int matches = 0;
        // On normalise en minuscules pour éviter les soucis "Java" vs "java"
        List<String> normalizedCandidateSkills = new ArrayList<>();
        for (String s : candidateSkills) normalizedCandidateSkills.add(s.trim().toLowerCase());

        for (String req : requiredSkills) {
            if (normalizedCandidateSkills.contains(req.trim().toLowerCase())) {
                matches++;
            }
        }

        // Calcul du pourcentage
        return ((double) matches / requiredSkills.size()) * 100.0;
    }
}