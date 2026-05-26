package com.civictn.platform.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * One-shot diagnostic logger that prints the resolved mail config at startup so we can
 * tell at a glance whether .env is loading and which EmailService bean activated.
 */
@Component
@Slf4j
public class StartupDiagnostics {

    @Value("${civic.mail.enabled:UNSET}") private String mailEnabled;
    @Value("${civic.mail.from-email:UNSET}") private String mailFrom;
    @Value("${spring.mail.username:UNSET}") private String mailUsername;
    @Value("${spring.mail.host:UNSET}") private String mailHost;
    @Value("${spring.mail.port:0}") private int mailPort;
    @Value("${MAIL_ENABLED:UNSET-ENV}") private String rawMailEnabledEnv;

    @EventListener(ApplicationReadyEvent.class)
    void logMailConfig() {
        log.info("==================== CIVIC TN MAIL CONFIG ====================");
        log.info("civic.mail.enabled        = {}", mailEnabled);
        log.info("MAIL_ENABLED (raw)        = {}", rawMailEnabledEnv);
        log.info("civic.mail.from-email     = {}", mailFrom);
        log.info("spring.mail.host          = {}", mailHost);
        log.info("spring.mail.port          = {}", mailPort);
        log.info("spring.mail.username      = {}", mailUsername);
        log.info("=============================================================");
        if (!"true".equalsIgnoreCase(mailEnabled)) {
            log.warn("MAIL DISABLED → SmtpEmailService inactive. OTPs will only be logged.");
            log.warn("To enable: set MAIL_ENABLED=true in .env AND restart.");
        }
    }
}
