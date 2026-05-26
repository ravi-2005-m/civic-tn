package com.civictn.platform.auth.service;

import com.civictn.platform.auth.entity.OtpToken;
import com.civictn.platform.auth.repository.OtpTokenRepository;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.common.util.StringUtils;
import com.civictn.platform.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final EmailService emailService;

    @Value("${civic.otp.length}") private int otpLength;
    @Value("${civic.otp.expiry-minutes}") private long expiryMinutes;

    /**
     * Generate, persist (hashed) and email an OTP.
     */
    @Transactional
    public void sendOtp(String email) {
        String otp = StringUtils.generateNumericOtp(otpLength);
        String hash = StringUtils.sha256Hex(otp);

        // Invalidate previous OTPs for this email — only one active OTP at a time
        otpTokenRepository.deleteByEmail(email);

        OtpToken token = OtpToken.builder()
                .email(email)
                .otpHash(hash)
                .expiresAt(Instant.now().plus(expiryMinutes, ChronoUnit.MINUTES))
                .used(false)
                .build();
        otpTokenRepository.save(token);

        emailService.sendOtpEmail(email, otp);
        log.info("OTP sent to {}", email);
    }

    /**
     * Returns true if the OTP matches the latest unused, unexpired token. Marks it used on success.
     */
    @Transactional
    public boolean verifyOtp(String email, String otp) {
        Optional<OtpToken> latest = otpTokenRepository.findTopByEmailOrderByCreatedAtDesc(email);
        if (latest.isEmpty()) throw ApiException.badRequest("No OTP requested for this email");

        OtpToken token = latest.get();
        if (token.getUsed()) throw ApiException.badRequest("OTP already used");
        if (token.getExpiresAt().isBefore(Instant.now())) throw ApiException.badRequest("OTP expired");

        if (!StringUtils.sha256Hex(otp).equals(token.getOtpHash())) {
            log.warn("Invalid OTP attempt for {}", email);
            return false;
        }
        token.setUsed(true);
        otpTokenRepository.save(token);
        return true;
    }
}
