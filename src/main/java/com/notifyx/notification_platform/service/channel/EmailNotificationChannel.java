
package com.notifyx.notification_platform.service.channel;

import com.notifyx.notification_platform.entity.Notification;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class EmailNotificationChannel {

    @Value("${spring.mail.host:localhost}")
    private String host;

    @Value("${spring.mail.port:1025}")
    private int port;

    public void send(Notification notification) {

        try {
            // Configure SMTP connection
            Properties properties = new Properties();
            properties.put("mail.smtp.host", host);
            properties.put("mail.smtp.port", String.valueOf(port));
            properties.put("mail.smtp.auth", "false");
            properties.put("mail.smtp.starttls.enable", "false");

            // Create mail session
            Session session = Session.getInstance(properties);

            // Construct email
            MimeMessage email = new MimeMessage(session);

            email.setFrom(new InternetAddress("no-reply@notifyx.local"));
            email.setRecipient(
                    Message.RecipientType.TO,
                    new InternetAddress(notification.getRecipient())
            );

            email.setSubject(
                    notification.getSubject() != null
                            ? notification.getSubject()
                            : "Notification from NotifyX"
            );

            email.setText(notification.getMessage());

            // Send email through SMTP
            Transport.send(email);

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Failed to send email to: " + notification.getRecipient(),
                    ex
            );
        }
    }
}
