import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
import io.github.cdimascio.dotenv.Dotenv;


public class EmailService {
    // Configuration SMTP (Exemple pour Gmail)
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();
    private static final String USERNAME = DOTENV.get("SMTP_USERNAME", "");
    private static final String PASSWORD = DOTENV.get("SMTP_PASSWORD", "");

    public static void sendActivationEmail(String recipientEmail, String userName) {
        
        // 1. Configuration des propriétés
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        // 2. Création de la session
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USERNAME, PASSWORD);
            }
        });

        try {
            // 3. Création du message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Votre compte JobBoard est activé !");

            // Contenu HTML du mail
            String htmlContent = "<h3>Bonjour " + userName + ",</h3>"
                    + "<p>Bonne nouvelle ! Votre compte a été validé par un administrateur.</p>"
                    + "<p>Vous pouvez désormais vous connecter et accéder à votre espace.</p>"
                    + "<br>"
                    + "<a href='http://localhost:8080/ProjetRecrutment/login'>Cliquez ici pour vous connecter</a>";

            message.setContent(htmlContent, "text/html; charset=utf-8");

            // 4. Envoi
            Transport.send(message);
            System.out.println("Email d'activation envoyé à " + recipientEmail);

        } catch (MessagingException e) {
            e.printStackTrace();
            System.err.println("Erreur lors de l'envoi de l'email : " + e.getMessage());
        }
    }
}