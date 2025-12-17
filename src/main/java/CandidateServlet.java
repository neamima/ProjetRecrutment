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

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            // --- 1. TÉLÉCHARGEMENT DU CV PRINCIPAL ---
            if ("/downloadCV".equals(path)) {
                // ... (Votre code existant pour le CV, pas de changement ici) ...
                // Je le remets pour le contexte
                Long targetId = null;
                String idParam = request.getParameter("id");
                
                if (idParam != null && user.getRole() == Role.ENTREPRISE) {
                    targetId = Long.parseLong(idParam);
                } else if (user.getRole() == Role.CANDIDATE) {
                    targetId = user.getId();
                }

                if (targetId != null) {
                    Candidate targetCandidate = em.find(Candidate.class, targetId);
                    if (targetCandidate != null && targetCandidate.getCvData() != null) {
                         response.setContentType("application/pdf");
                         response.setHeader("Content-Disposition", "inline; filename=\"" + targetCandidate.getCvFileName() + "\"");
                         response.getOutputStream().write(targetCandidate.getCvData());
                    } else {
                         response.getWriter().println("Aucun CV trouvé.");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/login");
                }
                return; 
            }  
            // --- 2. TÉLÉCHARGER UN DOCUMENT SUPPLÉMENTAIRE (CORRECTION ICI) ---
            // On remplace "/document/download" par "/downloadDoc" pour correspondre aux JSPs
            else if ("/downloadDoc".equals(path)) {
                Long docId = Long.parseLong(request.getParameter("id"));
                CandidateDocument doc = em.find(CandidateDocument.class, docId);

                if (doc != null) {
                    // SÉCURITÉ : Le propriétaire OU un recruteur/admin
                    boolean isOwner = (user.getRole() == Role.CANDIDATE && doc.getCandidate().getId().equals(user.getId()));
                    boolean isRecruiter = (user.getRole() == Role.ENTREPRISE || user.getRole() == Role.ADMIN);

                    if (isOwner || isRecruiter) {
                        // On définit le type mime générique ou pdf
                        response.setContentType("application/pdf"); 
                        response.setHeader("Content-Disposition", "inline; filename=\"" + doc.getFileName() + "\"");
                        response.getOutputStream().write(doc.getFileData());
                        return; // Stop, on a envoyé le fichier
                    }
                }
                response.getWriter().println("Accès refusé ou fichier introuvable.");
                return;
            }

            // --- 3. SÉCURITÉ GLOBALE (Si ce n'est pas un téléchargement) ---
            // Seuls les candidats peuvent voir le dashboard/profile
            if (user.getRole() != Role.CANDIDATE) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            // ... (Le reste de votre code doGet pour le dashboard/profile reste inchangé) ...
             Candidate candidate = em.find(Candidate.class, user.getId());
             List<CandidateDocument> docs = candidate.getDocuments();
             request.setAttribute("candidate", candidate);
             request.setAttribute("docs", docs);
             // etc...
             if (path == null || path.equals("/dashboard")) {
                 // ... chargement dashboard ...
                 List<Application> myApplications = em.createQuery("SELECT a FROM Application a WHERE a.candidate.id = :id ORDER BY a.dateCandidature DESC", Application.class).setParameter("id", user.getId()).getResultList();
                 List<Notification> notifications = em.createQuery("SELECT n FROM Notification n WHERE n.recipient.id = :id ORDER BY n.dateCreation DESC", Notification.class).setParameter("id", user.getId()).getResultList();   
                 request.setAttribute("myApplications", myApplications);
                 request.setAttribute("notifications", notifications);
                 request.getRequestDispatcher("/views/candidate/dashboard.jsp").forward(request, response);
             } else if (path.equals("/profile")) {
            	 
                 request.getRequestDispatcher("/views/candidate/profile.jsp").forward(request, response);
             } else if (path.equals("/offers")) {
                 // ... code offers ...
                 List<JobOffer> offers = em.createQuery("SELECT j FROM JobOffer j", JobOffer.class).getResultList();
                 List<Long> appliedOfferIds = em.createQuery("SELECT a.offer.id FROM Application a WHERE a.candidate.id = :candidateId", Long.class).setParameter("candidateId", user.getId()).getResultList();
                 request.setAttribute("offers", offers);
                 request.setAttribute("appliedOfferIds", appliedOfferIds);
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
                MatchingService.updateCandidateScores(em, candidate.getId());

                em.merge(candidate);
                em.getTransaction().commit();
                session.setAttribute("user", candidate); 

                response.sendRedirect(request.getContextPath() + "/candidate/dashboard?msg=updated");
            } else if (path.equals("/document/add")) {
                // --- AJOUTER UN DOCUMENT (Max 5) ---
                em.getTransaction().begin();
                Candidate candidate = em.find(Candidate.class, user.getId());
                
                // Vérification de la limite
                if (candidate.getDocuments().size() >= 5) {
                    response.sendRedirect(request.getContextPath() + "/candidate/profile?error=max_limit");
                } else {
                    Part filePart = request.getPart("newDocument");
                    if (filePart != null && filePart.getSize() > 0) {
                        try (InputStream inputStream = filePart.getInputStream()) {
                            byte[] fileBytes = inputStream.readAllBytes();
                            String fileName = filePart.getSubmittedFileName();
                            
                            CandidateDocument doc = new CandidateDocument(fileName, fileBytes, candidate);
                            candidate.addDocument(doc); // Met à jour la relation
                            
                            em.persist(doc);
                            em.getTransaction().commit();
                            response.sendRedirect(request.getContextPath() + "/candidate/dashboard?msg=doc_added");
                        }
                    } else {
                        response.sendRedirect(request.getContextPath() + "/candidate/dashboard?error=no_file");
                    }
                }
                if (em.getTransaction().isActive()) em.getTransaction().commit();

            } else if (path.equals("/document/delete")) {
                // --- SUPPRIMER UN DOCUMENT ---
                Long docId = Long.parseLong(request.getParameter("docId"));
                em.getTransaction().begin();
                CandidateDocument doc = em.find(CandidateDocument.class, docId);
                
                // Sécurité : On ne supprime que si le doc appartient au user connecté
                if (doc != null && doc.getCandidate().getId().equals(user.getId())) {
                    Candidate candidate = doc.getCandidate();
                    candidate.removeDocument(doc); // Important pour JPA
                    em.remove(doc);
                    em.merge(candidate);
                    em.getTransaction().commit();
                }
                response.sendRedirect(request.getContextPath() + "/candidate/profile?msg=doc_deleted");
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