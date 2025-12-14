// Assurez-vous d'importer votre Entité User
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class test {

    public static void main(String[] args) {
        System.out.println("----- DÉBUT DU TEST DE CONNEXION -----");

        EntityManagerFactory emf = null;
        EntityManager em = null;

        try {
            // 1. Chargement de la configuration (doit correspondre au name="" dans persistence.xml)
            emf = Persistence.createEntityManagerFactory("recrutementPU");
            em = emf.createEntityManager();

            System.out.println("✅ Connexion à la base de données RÉUSSIE !");
            
            // 2. Test d'une transaction (Insertion d'un utilisateur fictif)
            em.getTransaction().begin();

            User testUser = new User();
            testUser.setEmail("test@test.com");
            testUser.setPassword("123456");
            // Note: On ne définit pas le Role pour l'instant si c'est compliqué, 
            // mais l'important est que l'objet soit prêt.
            
            em.persist(testUser); // Sauvegarde dans la BDD
            
            em.getTransaction().commit();
            System.out.println("✅ Utilisateur de test inséré avec succès !");

        } catch (Exception e) {
            System.err.println("❌ ÉCHEC DE LA CONNEXION");
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
            if (emf != null) emf.close();
        }
        
        System.out.println("----- FIN DU TEST -----");
    }
}
