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
import java.util.Arrays;

@WebServlet(name = "EntrepriseServlet", urlPatterns = {"/entreprise/*"})
public class EntrepriseServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("recrutementPU");
    }

    // Méthode utilitaire pour vérifier la session
    private User getAuthenticatedEntreprise(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user != null && user.getRole() == Role.ENTREPRISE) {
            return user;
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getAuthenticatedEntreprise(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            if (path == null || path.equals("/dashboard")) {
                // --- DASHBOARD ---
                Entreprise entreprise = em.find(Entreprise.class, user.getId());
                request.setAttribute("entreprise", entreprise);
                
                List<JobOffer> offers = em.createQuery("SELECT j FROM JobOffer j WHERE j.entreprise.id = :id", JobOffer.class)
                                          .setParameter("id", entreprise.getId())
                                          .getResultList();
                List<Application> applications =  em.createQuery("SELECT A FROM Application A JOIN JobOffer O ON A.offer.id = O.id WHERE O.entreprise.id = :id",
						Application.class).setParameter("id", entreprise.getId())
						.getResultList();
                request.setAttribute("offers", offers);
                request.setAttribute("applications", applications);
                request.getRequestDispatcher("/views/entreprise/dashboard.jsp").forward(request, response);

            } else if (path.equals("/offer/create")) {
                // --- FORMULAIRE CRÉATION ---
                request.getRequestDispatcher("/views/entreprise/offer_form.jsp").forward(request, response);

            } else if (path.equals("/offer/edit")) {
                // --- FORMULAIRE ÉDITION ---
                Long id = Long.parseLong(request.getParameter("id"));
                JobOffer offer = em.find(JobOffer.class, id);
                
                // Sécurité : Vérifier que l'offre appartient bien à l'entreprise connectée
                if (offer != null && offer.getEntreprise().getId().equals(user.getId())) {
                    request.setAttribute("offer", offer);
                    request.getRequestDispatcher("/views/entreprise/offer_edit.jsp").forward(request, response);
                } else {
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?error=access_denied");
                }

            } else if (path.equals("/offer/candidates")) {
                // --- LISTE DES CANDIDATS POUR UNE OFFRE ---
                Long id = Long.parseLong(request.getParameter("id"));
                JobOffer offer = em.find(JobOffer.class, id);
                
                if (offer != null && offer.getEntreprise().getId().equals(user.getId())) {
                    // Récupérer les candidatures pour cette offre
                    List<Application> apps = em.createQuery("SELECT a FROM Application a WHERE a.offer.id = :offerId ORDER BY a.matchingScore DESC", Application.class)
                                               .setParameter("offerId", id)
                                               .getResultList();
                    
                    request.setAttribute("offer", offer);
                    request.setAttribute("applications", apps);
                    request.getRequestDispatcher("/views/entreprise/candidates_list.jsp").forward(request, response);
                } else {
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard");
                }
            }
        } finally {
            em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User user = getAuthenticatedEntreprise(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            if (path.equals("/offer/create")) {
                // --- CRÉATION ---
                Entreprise entreprise = em.find(Entreprise.class, user.getId());
                JobOffer offer = new JobOffer();
                populateOffer(offer, request, entreprise);
                em.persist(offer);
                em.getTransaction().commit();
                response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?msg=created");

            } else if (path.equals("/offer/update")) {
                // --- MISE À JOUR ---
                Long id = Long.parseLong(request.getParameter("id"));
                JobOffer offer = em.find(JobOffer.class, id);
                MatchingService.updateOfferScores(em, offer.getId());
                
                if (offer != null && offer.getEntreprise().getId().equals(user.getId())) {
                    populateOffer(offer, request, null); // null car l'entreprise ne change pas
                    em.merge(offer);
                    em.getTransaction().commit();
                    
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?msg=updated");
                } else {
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?error=error");
                }

            } else if (path.equals("/offer/delete")) {
                // --- SUPPRESSION SÉCURISÉE (CASCADÉE MANUELLEMENT) ---
                try {
                    Long id = Long.parseLong(request.getParameter("id"));
                    JobOffer offer = em.find(JobOffer.class, id);
                    
                    // Vérification de sécurité : l'offre appartient bien à l'entreprise connectée
                    if (offer != null && offer.getEntreprise().getId().equals(user.getId())) {
                        
                    	List<Application> apps = em.createQuery("SELECT a FROM Application a WHERE a.offer.id = :offerId", Application.class)
                                .setParameter("offerId", id)
                                .getResultList();

					     // 2. Créer une notification pour chaque candidat
					     for (Application app : apps) {
					         String msg = "L'offre '" + offer.getTitre() + "' à laquelle vous aviez postulé n'est plus disponible (Supprimée par le recruteur).";
					         Notification notif = new Notification(app.getCandidate(), msg);
					         em.persist(notif);
					     }
                    	
                        // ÉTAPE 1 : Supprimer d'abord toutes les candidatures liées à cette offre
                        // On utilise executeUpdate() pour une suppression de masse
                        int deletedApps = em.createQuery("DELETE FROM Application a WHERE a.offer.id = :offerId")
                                            .setParameter("offerId", id)
                                            .executeUpdate();
                        
                        System.out.println("Nettoyage : " + deletedApps + " candidatures supprimées pour l'offre " + id);

                        // ÉTAPE 2 : Supprimer l'offre elle-même (maintenant qu'elle est "libre")
                        em.remove(offer);
                        
                        em.getTransaction().commit();
                        response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?msg=deleted");
                    } else {
                        // Tentative de suppression d'une offre qui ne vous appartient pas
                        response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?error=unauthorized");
                    }
                } catch (NumberFormatException e) {
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?error=invalid_id");
                }
            }else if(path.equals("/application/status")) {
            	// --- CHANGER LE STATUT D'UNE CANDIDATURE ---
                Long appId = Long.parseLong(request.getParameter("appId"));
                String newStatus = request.getParameter("status"); // "ACCEPTED" ou "REJECTED"
                
                // Récupérer l'application
                Application app = em.find(Application.class, appId);
                
                // SÉCURITÉ : Vérifier que l'offre liée à la candidature appartient bien à l'entreprise connectée
                if (app != null && app.getOffer().getEntreprise().getId().equals(user.getId())) {
                    
                    app.setStatus(newStatus);
                    
                    // Optionnel : Ajouter une date de réponse ou un commentaire
                    
                    em.merge(app);
                    String msg = "Votre candidature pour le poste '" + app.getOffer().getTitre() + 
                            "' a été mise à jour : " + (newStatus.equals("ACCEPTED") ? "ACCEPTÉE ✅" : "REFUSÉE ❌");

                    Notification notif = new Notification(app.getCandidate(), msg);
                    em.persist(notif);
                    
                    em.getTransaction().commit();
                    
                    // Redirection vers la liste des candidats de cette offre
                    response.sendRedirect(request.getContextPath() + "/entreprise/offer/candidates?id=" + app.getOffer().getId() + "&msg=status_updated");
                } else {
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?error=unauthorized");
                }
            } else {
                    response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?error=error");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            throw new ServletException("Erreur traitement offre", e);
        } finally {
            em.close();
        }
    }

    // Helper pour remplir l'objet
    private void populateOffer(JobOffer offer, HttpServletRequest request, Entreprise entreprise) {
        offer.setTitre(request.getParameter("titre"));
        offer.setDescription(request.getParameter("description"));
        offer.setTypeContrat(request.getParameter("typeContrat"));
        offer.setLieu(request.getParameter("lieu"));
        offer.setSalaire(request.getParameter("salaire"));
        String skillsStr = request.getParameter("skills");
        if (skillsStr != null && !skillsStr.isEmpty()) {
            List<String> skillsList = new ArrayList<>(Arrays.asList(skillsStr.split("\\s*,\\s*")));
            offer.setRequiredSkills(skillsList);
        }
        if (entreprise != null) offer.setEntreprise(entreprise);
    }
}