package com.civictn.platform.notification.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * No-op {@link EmailService} for local development & tests. Active when
 * {@code civic.mail.enabled} is missing or {@code false}.
 *
 * <p>OTP codes are intentionally logged so developers can call /auth/verify-otp without a real mailbox.
 */
@Service
@ConditionalOnProperty(name = "civic.mail.enabled", havingValue = "false", matchIfMissing = true)
@Slf4j
public class NoopEmailService implements EmailService {

    @PostConstruct
    void announce() {
        log.warn("⚠️  NoopEmailService ACTIVE — civic.mail.enabled is false or unset. " +
                "OTPs will be logged to console only. Set MAIL_ENABLED=true in .env to send real email.");
    }

    @Override
    public void sendOtpEmail(String toEmail, String otpCode) {
        log.info("[NOOP-EMAIL][OTP] {} → code={}", toEmail, otpCode);
    }

    @Override
    public void sendPostStatusUpdate(String toEmail, String postTitle, String newStatus, Long postId) {
        log.info("[NOOP-EMAIL] to={} subject=\"Status update on your Civic TN post\" postId={} status={} title=\"{}\"",
                toEmail, postId, newStatus, postTitle);
    }

    @Override
    public void sendWelcomeEmail(String toEmail, String name) {
        log.info("[NOOP-EMAIL] to={} subject=\"Welcome to Civic TN\" name=\"{}\"", toEmail, name);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String name, String resetUrl) {
        log.info("[NOOP-EMAIL][RESET] {} → resetUrl={}", toEmail, resetUrl);
    }
}
