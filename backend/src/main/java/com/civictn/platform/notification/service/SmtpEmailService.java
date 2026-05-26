package com.civictn.platform.notification.service;

import com.civictn.platform.notification.template.EmailTemplates;
import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

/**
 * SMTP implementation of {@link EmailService} using Spring Boot's built-in
 * {@link JavaMailSender}. Talks SMTP directly — no third-party REST API.
 *
 * <p>Active when {@code civic.mail.enabled=true}. SMTP host/port/credentials come from
 * standard Spring Boot {@code spring.mail.*} properties (Gmail by default).
 *
 * <p>All failures are caught and logged — auth/onboarding flows must not break because of an
 * upstream SMTP outage.
 */
@Service
@Primary
@ConditionalOnProperty(name = "civic.mail.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${civic.mail.from-email}") private String fromEmail;
    @Value("${civic.mail.from-name:Civic TN}") private String fromName;
    @Value("${civic.frontend.base-url:http://localhost:5173}") private String frontendBaseUrl;
    @Value("${spring.mail.host:unknown}") private String smtpHost;
    @Value("${spring.mail.port:0}") private int smtpPort;

    @PostConstruct
    void announce() {
        log.info("✅ SmtpEmailService ACTIVE — outbound mail via {}:{} as {}",
                smtpHost, smtpPort, fromEmail);
    }

    @Override
    public void sendOtpEmail(String toEmail, String otpCode) {
        send(toEmail, "Your Civic TN OTP", EmailTemplates.otp(otpCode));
    }

    @Override
    public void sendPostStatusUpdate(String toEmail, String postTitle, String newStatus, Long postId) {
        send(toEmail,
                "Status update on your Civic TN post",
                EmailTemplates.postStatusUpdate(postTitle, newStatus, postId, frontendBaseUrl));
    }

    @Override
    public void sendWelcomeEmail(String toEmail, String name) {
        send(toEmail, "Welcome to Civic TN", EmailTemplates.welcome(name));
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String name, String resetUrl) {
        send(toEmail, "Reset your Civic TN password", EmailTemplates.passwordReset(name, resetUrl));
    }

    private void send(String toEmail, String subject, String htmlBody) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("SMTP: skipping send — recipient email is blank (subject={})", subject);
            return;
        }
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, false, "UTF-8");
            helper.setFrom(fromEmail, fromName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // true = HTML
            mailSender.send(msg);
            log.info("SMTP: sent email to={} subject=\"{}\"", toEmail, subject);
        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("SMTP: send failed to={} subject=\"{}\": {}", toEmail, subject, e.getMessage());
        } catch (Exception e) {
            // org.springframework.mail.MailException + any unexpected upstream failure
            log.error("SMTP: unexpected send failure to={} subject=\"{}\": {}", toEmail, subject, e.getMessage());
        }
    }
}
