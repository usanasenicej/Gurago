package com.ecom.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:}")
    private String fromEmail;
    
    @Value("${EMAIL_FROM:no-reply@example.com}")
    private String defaultFromEmail;

    public void sendVerificationEmail(String to, String username, String verificationToken) {
        String from = fromEmail.isEmpty() ? defaultFromEmail : fromEmail;
        String subject = "Verify your email address";
        String body = String.format(
            "Hello %s,\n\n" +
            "Please click the link below to verify your email address:\n\n" +
            "http://localhost:8080/api/users/verify?token=%s\n\n" +
            "If you didn't create an account, please ignore this email.\n\n" +
            "Best regards,\n" +
            "E-Commerce Team",
            username, verificationToken
        );

        sendEmail(from, to, subject, body);
    }

    public void sendPasswordResetEmail(String to, String username, String resetToken) {
        String from = fromEmail.isEmpty() ? defaultFromEmail : fromEmail;
        String subject = "Password Reset Request";
        String body = String.format(
            "Hello %s,\n\n" +
            "You requested a password reset. Please use the following code to reset your password:\n\n" +
            "Reset Code: %s\n\n" +
            "This code will expire in 1 hour.\n\n" +
            "If you didn't request this, please ignore this email.\n\n" +
            "Best regards,\n" +
            "E-Commerce Team",
            username, resetToken
        );

        sendEmail(from, to, subject, body);
    }

    public void sendOrderConfirmationEmail(String to, String username, String orderId) {
        String from = fromEmail.isEmpty() ? defaultFromEmail : fromEmail;
        String subject = "Order Confirmation";
        String body = String.format(
            "Hello %s,\n\n" +
            "Your order #%s has been confirmed and is being processed.\n\n" +
            "Thank you for your purchase!\n\n" +
            "Best regards,\n" +
            "E-Commerce Team",
            username, orderId
        );

        sendEmail(from, to, subject, body);
    }

    private void sendEmail(String from, String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't throw to avoid breaking the flow
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
        }
    }
}
