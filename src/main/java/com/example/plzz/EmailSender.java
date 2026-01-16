package com.example.plzz;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

public class EmailSender {

    public static void send(String to, String subject, String messageBody) throws MessagingException {
        final String from = "pyrohassan786@gmail.com";
        final String password = "shnb ayhn iyxj vzdf";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from, "Vote Fusion"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);


            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(messageBody, "utf-8");

            MimeMultipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);

            message.setContent(multipart);

            System.out.println("Sending email to: " + to);
            System.out.println("Subject: " + subject);
            System.out.println("Message:\n" + messageBody);

            Transport.send(message);
            System.out.println("Email sent successfully to " + to);
        } catch (MessagingException | UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }
}
