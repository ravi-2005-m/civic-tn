package com.civictn.platform.notification.service;

/**
 * Outbound email facade. Implementations: BrevoEmailService (prod), NoopEmailService (dev/test).
 */
public interface EmailService {
    void sendOtpEmail(String toEmail, String otpCode);
    void sendPostStatusUpdate(String toEmail, String postTitle, String newStatus, Long postId);
    void sendWelcomeEmail(String toEmail, String name);
    void sendPasswordResetEmail(String toEmail, String name, String resetUrl);
}
