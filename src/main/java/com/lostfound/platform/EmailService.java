package com.lostfound.platform;

import com.lostfound.platform.entity.Match;
import com.lostfound.platform.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendMatchNotification(Match match) {
        User lostOwner = match.getLostReport().getUser();
        User foundReporter = match.getFoundReport().getUser();

        String subject = "High-Confidence Match Found for Your Lost Item!";
        String message = String.format(
            "Hello,\n\nA high-confidence match (score: %.2f) has been found for your lost item '%s'.\n\n" +
            "The found item '%s' was reported by %s (email: %s).\n\n" +
            "Log in to your account to view the match and chat with the other user.\n\n" +
            "Best regards,\nKoFound Team",
            match.getScore(),
            match.getLostReport().getTitle(),
            match.getFoundReport().getTitle(),
            foundReporter.getName(),
            foundReporter.getEmail()
        );

        sendEmail(lostOwner.getEmail(), subject, message);
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(fromEmail);
        email.setTo(to);
        email.setSubject(subject);
        email.setText(text);
        mailSender.send(email);
        System.out.println("Email sent to: " + to);
    }

    public void sendVerificationCode(String to, String code) {
        String subject = "Your Verification Code - KoFound";
        String text = "Hello,\n\nYour verification code is: " + code + "\n\nThis code will expire in 10 minutes.\n\nEnter it on the verification page to complete your registration.\n\nBest regards,\nKoFound Team";
        sendEmail(to, subject, text);
    }
}
