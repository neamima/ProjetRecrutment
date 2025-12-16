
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

@WebServlet(name = "AuthServlet", urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        try {
            emf = Persistence.createEntityManagerFactory("recrutementPU");
        } catch (Exception e) {
            throw new ServletException("Erreur d'init JPA", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String path = request.getServletPath();

        if ("/login".equals(path)) {
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            
        } else if ("/register".equals(path)) {
            // Gestion de l'affichage des formulaires selon le paramètre URL
            String type = request.getParameter("type");
            
            if ("candidate".equals(type)) {
                request.getRequestDispatcher("/views/candidate/register.jsp").forward(request, response);
            } else if ("entreprise".equals(type)) {
                request.getRequestDispatcher("/views/entreprise/register.jsp").forward(request, response);
            } else {
                // Si aucun type, on affiche la page de choix
                request.getRequestDispatcher("/register.jsp").forward(request, response);
            }
            
        } else if ("/logout".equals(path)) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String path = request.getServletPath();
        EntityManager em = emf.createEntityManager();

        try {
            if ("/register".equals(path)) {
                // --- LOGIQUE D'INSCRIPTION POLYMORPHE ---
                String type = request.getParameter("type");
                
                // Champs communs (User)
                String email = request.getParameter("email");
                String password = request.getParameter("password");

                User userToPersist = null;

                if ("candidate".equals(type)) {
                    // 1. Création de l'objet Candidate
                    Candidate cand = new Candidate();
                    cand.setEmail(email);
                    cand.setPassword(password);
                    cand.setRole(Role.CANDIDATE); // Important pour le login futur
                    
                    // Champs spécifiques Candidate
                    cand.setNom(request.getParameter("nom"));
                    cand.setPrenom(request.getParameter("prenom"));
                    cand.setTitreProfil(request.getParameter("titreProfil"));
                    
                    userToPersist = cand; // Le polymorphisme opère ici

                } else if ("entreprise".equals(type)) {
                    // 2. Création de l'objet Entreprise
                    Entreprise ent = new Entreprise();
                    ent.setEmail(email);
                    ent.setPassword(password);
                    ent.setRole(Role.ENTREPRISE);
                    
                    // Champs spécifiques Entreprise
                    ent.setNomEntreprise(request.getParameter("nomEntreprise"));
                    ent.setSecteurActivite(request.getParameter("secteurActivite"));
                    ent.setDescription(request.getParameter("description"));
                    
                    userToPersist = ent;
                }

                if (userToPersist != null) {
                    em.getTransaction().begin();
                    em.persist(userToPersist); // Sauvegarde User + (Candidate OU Entreprise)
                    em.getTransaction().commit();
                    response.sendRedirect(request.getContextPath() + "/login?msg=welcome");
                } else {
                    response.sendRedirect(request.getContextPath() + "/register?error=invalid_type");
                }

            } else if ("/login".equals(path)) {
                // --- LOGIQUE DE LOGIN EXISTANTE ---
                // (Je reprends votre logique précédente telle quelle)
                String email = request.getParameter("email");
                String password = request.getParameter("password");

                try {
                    User user = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                              .setParameter("email", email)
                              .getSingleResult();

                    if (user != null && user.getPassword().equals(password)) {
                    	if (!user.getIsActive() && user.getRole() != Role.ADMIN) {
                            // On bloque l'accès, sauf pour l'Admin qui est toujours actif
                            request.setAttribute("error", "Votre compte est en attente de validation par un administrateur.");
                            request.getRequestDispatcher("/login.jsp").forward(request, response);
                            return;
                        }
                    	
                        HttpSession session = request.getSession();
                        session.setAttribute("user", user);
                        
                        if (user.getRole() == Role.CANDIDATE) {
                            response.sendRedirect(request.getContextPath() + "/candidate/dashboard");
                        } else if (user.getRole() == Role.ENTREPRISE) { // Ajoutez le "else if"
                            response.sendRedirect(request.getContextPath() + "/entreprise/dashboard");
                        } else if (user.getRole() == Role.ADMIN) { // Ajoutez ce bloc pour l'Admin
                            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                        }
                    } else {
                        request.setAttribute("error", "Email/Mot de passe incorrect");
                        request.getRequestDispatcher("/login.jsp").forward(request, response);
                    }
                } catch (Exception e) {
                    request.setAttribute("error", "Compte introuvable");
                    request.getRequestDispatcher("/login.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            throw new ServletException("Erreur technique", e);
        } finally {
            em.close();
        }
    }
}