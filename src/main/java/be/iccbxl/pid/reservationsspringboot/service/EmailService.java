package be.iccbxl.pid.reservationsspringboot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.application.frontend-url}")
    private String frontendUrl;

    public void sendRegistrationMail(String to, String firstname) {
        send(to, "Bienvenue sur Réservations",
                "Bonjour " + firstname + ",\n\n"
                        + "Votre inscription est confirmée.\n\n"
                        + "Vous pouvez vous connecter ici :\n" + frontendUrl + "/login");
    }

    public void sendPasswordResetMail(String to, String token) {
        String url = frontendUrl + "/reset-password?token=" + token;

        System.out.println(url);   //DEBUG

        send(to, "Réinitialisation du mot de passe",
                "Vous avez demandé la réinitialisation du mot de passe.\n\n"
                        + "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n" + url
                        + "\n\nCe lien expire dans 1 heure.\nSi vous n'avez pas demandé cela, ignorez cet e-mail.");
    }

    private void send(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (MailException e) {
            System.err.println(e.getMessage());
            //TODO Notify user & log error
        }
    }
}