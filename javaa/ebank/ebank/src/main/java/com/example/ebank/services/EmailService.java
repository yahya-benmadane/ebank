package com.example.ebank.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendCredentialsEmail(String to, String login, String rawPassword) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Vos accès eBank");

        String text = "Bonjour,\n\n"
                + "Votre compte client a été créé avec succès.\n\n"
                + "Voici vos identifiants de connexion :\n"
                + "Login : " + login + "\n"
                + "Mot de passe : " + rawPassword + "\n\n"
                + "Merci de vous connecter et de changer votre mot de passe après la première connexion.\n\n"
                + "Cordialement,\n"
                + "Mon & Binome Bank";

        message.setText(text);

        mailSender.send(message);
    }
}
