package onetoone.Email;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {
    private final JavaMailSender mailSender;
    // Springboot object that sends the email
    public EmailService(JavaMailSender mailSender)
    {
        this.mailSender = mailSender;
    }

    // sends basic plain text email

    public void sendEmail(String to, String subject, String body)
    {
        SimpleMailMessage msg = new SimpleMailMessage();
        // create email message
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(body);
        // sends email message
        mailSender.send(msg);
    }
}
