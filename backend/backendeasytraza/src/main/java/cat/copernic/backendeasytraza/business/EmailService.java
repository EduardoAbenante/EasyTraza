package cat.copernic.backendeasytraza.business;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Servei encarregat de l'enviament de correus electrònics.
 * Actualment s'utilitza per enviar codis de recuperació de contrasenya.
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param mailSender Implementació de JavaMailSender configurada al projecte
     */
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envia un correu amb un codi temporal de recuperació de contrasenya.
     *
     * @param to   Adreça de correu del destinatari
     * @param code Codi temporal generat
     */
    public void sendResetCode(String to, String code) {

        logger.info("Enviant codi de recuperació a {}", to);

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("Codi de recuperació de contrasenya");
        msg.setText("El teu codi temporal és: " + code + "\nCaduca en 10 minuts.");

        mailSender.send(msg);

        logger.info("Correu de recuperació enviat correctament a {}", to);
    }
}
