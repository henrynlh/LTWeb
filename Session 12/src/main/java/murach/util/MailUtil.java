package murach.util;

import java.util.Properties;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MailUtil {

    public static void sendMail(String to, String subject, String body,
            boolean bodyIsHTML) throws MessagingException {

        // 1 - get a mail session
        String from = System.getenv("SMTP_FROM");
        if (from == null || from.isBlank()) {
            throw new MessagingException("Set SMTP_FROM before sending email.");
        }

        String host = System.getenv().getOrDefault("SMTP_HOST", "localhost");
        boolean local = host.equalsIgnoreCase("localhost") || host.equals("127.0.0.1");
        String protocol = local ? "smtp" : "smtps";
        String prefix = "mail." + protocol + ".";

        Properties props = new Properties();
        props.setProperty("mail.transport.protocol", protocol);
        props.setProperty(prefix + "host", host);
        props.setProperty(prefix + "port", System.getenv().getOrDefault("SMTP_PORT",
                local ? "25" : "465"));
        props.setProperty(prefix + "connectiontimeout", "5000");
        props.setProperty(prefix + "timeout", "5000");
        props.setProperty(prefix + "writetimeout", "5000");
        if (!local) {
            props.setProperty(prefix + "auth", "true");
            props.setProperty(prefix + "ssl.checkserveridentity", "true");
        }
        Session session = Session.getInstance(props);

        // 2 - create a message
        MimeMessage message = new MimeMessage(session);
        message.setSubject(subject, "UTF-8");
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body, "UTF-8");
        }

        // 3 - address the message
        message.setFrom(new InternetAddress(from, true));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to, true));

        // 4 - send the message
        if (local) {
            Transport.send(message);
        } else {
            String username = System.getenv("SMTP_USER");
            String password = System.getenv("SMTP_PASSWORD");
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                throw new MessagingException("Set SMTP_USER and SMTP_PASSWORD for remote SMTP.");
            }
            message.saveChanges();
            try (Transport transport = session.getTransport()) {
                transport.connect(username, password);
                transport.sendMessage(message, message.getAllRecipients());
            }
        }
    }
}
