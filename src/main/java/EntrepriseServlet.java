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

@WebServlet(name = "EntrepriseServlet", urlPatterns = {"/entreprise/*"})
public class EntrepriseServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("recrutementPU");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. VÉRIFICATION DE SÉCURITÉ
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.ENTREPRISE) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            // 2. ROUTAGE DES VUES
            if (path == null || path.equals("/dashboard")) {
                // Charger quelques stats ou les dernières offres pour le dashboard
                Entreprise entreprise = em.find(Entreprise.class, user.getId());
                request.setAttribute("entreprise", entreprise);
                
                // Récupérer les offres de cette entreprise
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
                // Afficher le formulaire de création
                request.getRequestDispatcher("/views/entreprise/offer_form.jsp").forward(request, response);

            } else if (path.equals("/search")) {
                // Page de recherche de candidats (optionnel pour l'instant)
                request.getRequestDispatcher("/views/entreprise/search.jsp").forward(request, response);
            }
        } finally {
            em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // VÉRIFICATION SÉCURITÉ
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || user.getRole() != Role.ENTREPRISE) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            // 3. TRAITEMENT DES FORMULAIRES
            if (path.equals("/offer/create")) {
                // Création d'une nouvelle offre
                String titre = request.getParameter("titre");
                String description = request.getParameter("description");
                String typeContrat = request.getParameter("typeContrat"); // CDI, CDD...
                String lieu = request.getParameter("lieu");
                String salaire = request.getParameter("salaire"); // Optionnel

                em.getTransaction().begin();
                
                // On récupère l'objet Entreprise complet via l'ID de session
                Entreprise entreprise = em.find(Entreprise.class, user.getId());
                
                JobOffer offer = new JobOffer();
                offer.setTitre(titre);
                offer.setDescription(description);
                offer.setTypeContrat(typeContrat);
                offer.setLieu(lieu);
                offer.setSalaire(salaire);
                offer.setEntreprise(entreprise); // Lien crucial !

                em.persist(offer);
                em.getTransaction().commit();

                // Retour au dashboard avec message de succès
                response.sendRedirect(request.getContextPath() + "/entreprise/dashboard?msg=offerCreated");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            throw new ServletException("Erreur lors de la création de l'offre", e);
        } finally {
            em.close();
        }
    }
}