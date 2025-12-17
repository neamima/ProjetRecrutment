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

@WebServlet(name = "AdminServlet", urlPatterns = {"/admin/*"})
public class AdminServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() {
        emf = Persistence.createEntityManagerFactory("recrutementPU");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. SÉCURITÉ : VÉRIFIER SI C'EST UN ADMIN
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.ADMIN) {
            // Si pas admin, on renvoie vers le login ou l'accueil
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            if (path == null || path.equals("/dashboard")) {
                // 2. RÉCUPÉRATION DES DONNÉES
                
                // Liste des Candidats
                List<Candidate> candidates = em.createQuery("SELECT c FROM Candidate c", Candidate.class).getResultList();
                
                // Liste des Entreprises
                List<Entreprise> entreprises = em.createQuery("SELECT e FROM Entreprise e", Entreprise.class).getResultList();
                List<JobOffer> offers = em.createQuery("SELECT j FROM JobOffer j", JobOffer.class).getResultList();
                List<Application> applications = em.createQuery("SELECT a FROM Application a ORDER BY a.dateCandidature DESC", Application.class).getResultList();

                // Statistiques simples
                request.setAttribute("nbCandidates", candidates.size());
                request.setAttribute("nbEntreprises", entreprises.size());
                request.setAttribute("nbOffers", offers.size()); // Nouveau
                request.setAttribute("nbApps", applications.size());
                
                request.setAttribute("candidates", candidates);
                request.setAttribute("entreprises", entreprises);
                request.setAttribute("offers", offers);         // Nouveau
                request.setAttribute("applications", applications);

                request.getRequestDispatcher("/views/admin/dashboard.jsp").forward(request, response);
            }
        } finally {
            em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // SÉCURITÉ ADMIN
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.ADMIN) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
        	em.getTransaction().begin();
            if (path.equals("/user/delete")) {
                // --- SUPPRESSION D'UN UTILISATEUR ---
                Long userId = Long.parseLong(request.getParameter("id"));
                
                
                User userToDelete = em.find(User.class, userId);

                if (userToDelete != null) {
                    // NOTE : Si l'utilisateur a des dépendances (Offres, Candidatures),
                    // il faut souvent les supprimer avant ou avoir configuré "CascadeType.REMOVE" ou "ON DELETE CASCADE" en SQL.
                    // Ici, on tente une suppression directe via JPA.
                    
                    if (userToDelete.getRole() == Role.CANDIDATE) {
                        // Supprimer les candidatures associées avant de supprimer le user
                    	
                    	em.createQuery("DELETE FROM Notification n WHERE n.recipient.id = :id")
                        .setParameter("id", userId).executeUpdate();
                        em.createQuery("DELETE FROM Application a WHERE a.candidate.id = :id")
                          .setParameter("id", userId).executeUpdate();
                    } else if (userToDelete.getRole() == Role.ENTREPRISE) {
                        // Supprimer les offres (et donc les candidatures liées aux offres)
                        // C'est complexe, pour l'instant on supprime l'user, en espérant que le Cascade JPA sur Entreprise->Offers fonctionne
                    	List<JobOffer> offers = em.createQuery("SELECT j FROM JobOffer j WHERE j.entreprise.id = :id", JobOffer.class)
                                .setParameter("id", userId)
                                .getResultList();
                    	for(JobOffer offer : offers) {
                    		em.createQuery("DELETE FROM Application a WHERE a.offer.id = :id")
                    		.setParameter("id", offer.getId()).executeUpdate();
                    		em.remove(offer);
                    	}
                    	em.createQuery("DELETE FROM Notification n WHERE n.recipient.id = :id")
                        .setParameter("id", userId).executeUpdate();
                    }

                    em.remove(userToDelete);
                    em.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard?msg=deleted");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=notfound");
                }
            } else if (path.equals("/offer/delete")) {
                // --- SUPPRESSION D'UNE OFFRE (MODÉRATION) ---
                Long id = Long.parseLong(request.getParameter("id"));
                JobOffer offer = em.find(JobOffer.class, id);
                if (offer != null) {
                    // Nettoyage des candidatures liées avant suppression
                    em.createQuery("DELETE FROM Application a WHERE a.offer.id = :id")
                      .setParameter("id", id).executeUpdate();
                    em.remove(offer);
                }
                em.getTransaction().commit();
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?msg=action_done");
                
            } else if (path.equals("/application/devoile")) {
            	Long id = Long.parseLong(request.getParameter("id"));
                Application app = em.find(Application.class, id);
                app.setIsVisible(true);
                em.merge(app);
                em.getTransaction().commit();
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?msg=action_done");
            } else if (path.equals("/application/cache")) {
            	Long id = Long.parseLong(request.getParameter("id"));
                Application app = em.find(Application.class, id);
                app.setIsVisible(false);
                em.merge(app);
                em.getTransaction().commit();
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?msg=action_done");
            }else if (path.equals("/application/delete")) {
                // --- SUPPRESSION D'UNE CANDIDATURE ---
                Long id = Long.parseLong(request.getParameter("id"));
                Application app = em.find(Application.class, id);
                if (app != null) {
                    em.remove(app);
                }
                em.getTransaction().commit();
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?msg=action_done");
            } else if (path.equals("/user/activate")) {
                // --- ACTIVATION D'UN COMPTE ---
            	System.out.println("-----------------");
                Long userId = Long.parseLong(request.getParameter("id"));
                
                //em.getTransaction().begin();
                User userToActivate = em.find(User.class, userId);
                
                if (userToActivate != null) {
                    userToActivate.setIsActive(true); // On active le compte
                    em.merge(userToActivate);
                    new Thread(() -> {
                        // On récupère le nom selon le rôle pour personnaliser le mail
                        String name = "Utilisateur";
                        if (userToActivate instanceof Candidate) {
                            name = ((Candidate) userToActivate).getPrenom();
                        } else if (userToActivate instanceof Entreprise) {
                            name = ((Entreprise) userToActivate).getNomEntreprise();
                        }
                        
                        // Appel du service
                        EmailService.sendActivationEmail(userToActivate.getEmail(), name);
                    }).start();
                    
                    em.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard?msg=activated");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=error");
                }
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=constraint");
        } finally {
            em.close();
        }
    }
}