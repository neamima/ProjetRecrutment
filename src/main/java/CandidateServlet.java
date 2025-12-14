import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig; // IMPORT IMPORTANT
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part; // Pour gérer le fichier
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

@WebServlet(name = "CandidateServlet", urlPatterns = {"/candidate/*"})
@MultipartConfig( // CONFIGURATION OBLIGATOIRE POUR L'UPLOAD
    fileSizeThreshold = 1024 * 1024 * 1, // 1 MB
    maxFileSize = 1024 * 1024 * 10,      // 10 MB max
    maxRequestSize = 1024 * 1024 * 15    // 15 MB total
)
public class CandidateServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("recrutementPU");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.CANDIDATE) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            Candidate candidate = em.find(Candidate.class, user.getId());

            // --- NOUVELLE FONCTIONNALITÉ : TÉLÉCHARGER LE CV ---
            if ("/downloadCV".equals(path)) {
                if (candidate.getCvData() != null) {
                    response.setContentType("application/pdf");
                    response.setHeader("Content-Disposition", "inline; filename=\"" + candidate.getCvFileName() + "\"");
                    response.getOutputStream().write(candidate.getCvData());
                } else {
                    response.getWriter().println("Aucun CV trouvé.");
                }
                return; // On arrête l'exécution ici pour ne pas envoyer de JSP
            }
            // ---------------------------------------------------

            request.setAttribute("candidate", candidate);

            if (path == null || path.equals("/dashboard")) {
                request.getRequestDispatcher("/views/candidate/dashboard.jsp").forward(request, response);
            } else if (path.equals("/profile")) {
                request.getRequestDispatcher("/views/candidate/profile.jsp").forward(request, response);
            } else if (path.equals("/offers")) {
                List<JobOffer> offers = em.createQuery("SELECT j FROM JobOffer j", JobOffer.class).getResultList();
                request.setAttribute("offers", offers);
                request.getRequestDispatcher("/views/candidate/offers_list.jsp").forward(request, response);
            }
        } finally {
            em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.CANDIDATE) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            if (path.equals("/profile/update")) {
                em.getTransaction().begin();
                Candidate candidate = em.find(Candidate.class, user.getId());
                
                candidate.setNom(request.getParameter("nom"));
                candidate.setPrenom(request.getParameter("prenom"));
                candidate.setTitreProfil(request.getParameter("titreProfil"));
                
                // --- GESTION DE L'UPLOAD DU FICHIER PDF ---
                Part filePart = request.getPart("cvFile"); // Doit correspondre au name="" dans le JSP
                
                if (filePart != null && filePart.getSize() > 0) {
                    // Lecture des octets du fichier
                    try (InputStream inputStream = filePart.getInputStream()) {
                        byte[] fileBytes = inputStream.readAllBytes();
                        candidate.setCvData(fileBytes);
                        candidate.setCvFileName(filePart.getSubmittedFileName());
                    }
                }
                // ------------------------------------------

                String skillsStr = request.getParameter("skills");
                if (skillsStr != null && !skillsStr.isEmpty()) {
                    List<String> skillsList = new ArrayList<>(Arrays.asList(skillsStr.split("\\s*,\\s*")));
                    candidate.setSkills(skillsList);
                }

                em.merge(candidate);
                em.getTransaction().commit();
                session.setAttribute("user", candidate); 

                response.sendRedirect(request.getContextPath() + "/candidate/dashboard?msg=updated");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            throw new ServletException("Erreur update profil", e);
        } finally {
            em.close();
        }
    }
}