package Web.Intranet.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.standard.expression.MessageExpression;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;


@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    public void envoyerEmail(String destinataire, String sujet, String corps){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(corps);
        message.setFrom("noreply@flexos.tn");
        mailSender.send(message);
    }    


    public void envoyerEmailAvecPiece(String destinataire, String sujet, String corps, byte[] pieceJointe, String nomFichier) throws MessagingException{
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(destinataire); 
        helper.setSubject(sujet);
        helper.setText(corps);
        helper.setFrom("noreply@flexos.tn");
        helper.addAttachment(nomFichier, new ByteArrayResource(pieceJointe));

        mailSender.send(message);
    }

}
