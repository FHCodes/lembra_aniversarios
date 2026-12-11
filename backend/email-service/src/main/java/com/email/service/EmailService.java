package com.email.service;

import com.email.dto.RequestEmail;
import com.email.exception.EmailSendException;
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

    public void sendEmailText(RequestEmail requestEmail) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(requestEmail.to());
            message.setSubject(requestEmail.subject());
            message.setText(requestEmail.text());
            mailSender.send(message);
        }
        catch (Exception e) {
            throw new EmailSendException("Error sending email", e);
        }
    }
}
