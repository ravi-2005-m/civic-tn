package com.civictn.platform.auth.service;

import com.civictn.platform.auth.dto.*;
import com.civictn.platform.auth.entity.PasswordResetToken;
import com.civictn.platform.auth.entity.RefreshToken;
import com.civictn.platform.auth.entity.Role;
import com.civictn.platform.auth.entity.User;
import com.civictn.platform.auth.repository.PasswordResetTokenRepository;
import com.civictn.platform.auth.repository.RefreshTokenRepository;
import com.civictn.platform.auth.repository.UserRepository;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.common.util.StringUtils;
import com.civictn.platform.constituency.entity.Constituency;
import com.civictn.platform.constituency.service.PincodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final PincodeService pincodeService;
    private final com.civictn.platform.notification.service.EmailService emailService;

    @Value("${civic.jwt.refresh-token-expiry-days}") private long refreshExpiryDays;
    @Value("${civic.frontend.base-url}") private String frontendBaseUrl;

    @Transactional
    public UserDto register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw ApiException.conflict("Email already registered");

        Constituency constituency = pincodeService.resolveConstituencyByPincode(req.getPincode())
                .orElseThrow(() -> ApiException.badRequest(
                        "Pincode " + req.getPincode() + " is not mapped to a TN constituency"));

        User user = User.builder()
                .email(req.getEmail().toLowerCase().trim())
                .phone(req.getPhone())
                .name(req.getName().trim())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .constituency(constituency)
                .role(Role.USER)
                .emailVerified(false)
                .build();
        userRepository.save(user);
        log.info("Registered user id={} email={} constituency={}",
                user.getId(), user.getEmail(), constituency.getNumber());

        // Auto-trigger verification OTP. OtpService logs success/failure; we never
        // throw here because email outage must not roll back the registration.
        try {
            otpService.sendOtp(user.getEmail());
        } catch (Exception e) {
            log.error("Failed to auto-send OTP for newly-registered user {}: {}",
                    user.getEmail(), e.getMessage());
        }

        // Welcome email — fire-and-forget. Failure must not break registration.
        try {
            emailService.sendWelcomeEmail(user.getEmail(), user.getName());
        } catch (Exception e) {
            log.warn("Failed to send welcome email to {}: {}", user.getEmail(), e.getMessage());
        }

        return UserDto.from(user);
    }

    @Transactional
    public void sendOtp(String email) {
        // For privacy: do not reveal whether the email is registered.
        userRepository.findByEmail(email).ifPresentOrElse(
                u -> otpService.sendOtp(u.getEmail()),
                () -> log.info("OTP requested for unregistered email: {}", email)
        );
    }

    @Transactional
    public UserDto verifyOtp(OtpVerifyRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> ApiException.notFound("User not found"));
        if (!otpService.verifyOtp(req.getEmail(), req.getOtp()))
            throw ApiException.badRequest("Invalid OTP");
        user.setEmailVerified(true);
        userRepository.save(user);
        return UserDto.from(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail().toLowerCase().trim())
                .orElseThrow(() -> ApiException.unauthorized("Invalid credentials"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash()))
            throw ApiException.unauthorized("Invalid credentials");
        if (!Boolean.TRUE.equals(user.getEmailVerified()))
            throw ApiException.forbidden("Email not verified");
        // "Remember me" extends the refresh-token lifetime to 90 days. Otherwise we use the
        // standard expiry from civic.jwt.refresh-token-expiry-days.
        long expiryDays = Boolean.TRUE.equals(req.getRememberMe()) ? 90L : refreshExpiryDays;
        return issueTokens(user, expiryDays);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        String hash = StringUtils.sha256Hex(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
        if (stored.getRevoked() || stored.getExpiresAt().isBefore(Instant.now()))
            throw ApiException.unauthorized("Refresh token expired or revoked");
        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> ApiException.unauthorized("User not found"));
        // Rotate: revoke old, issue new — preserve the original token's remaining lifetime
        // by calculating days-until-expiry from the old token (so "remember me" sessions
        // stay long after a refresh, and standard sessions stay standard).
        long daysRemaining = Math.max(1L,
                ChronoUnit.DAYS.between(Instant.now(), stored.getExpiresAt()));
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(user, daysRemaining);
    }

    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    private AuthResponse issueTokens(User user, long refreshDays) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefresh = newRandomToken();
        RefreshToken rt = RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(StringUtils.sha256Hex(rawRefresh))
                .expiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS))
                .revoked(false)
                .build();
        refreshTokenRepository.save(rt);
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefresh)
                .tokenType("Bearer")
                .expiresInSeconds(jwtService.getAccessExpirySeconds())
                .user(UserDto.from(user))
                .build();
    }

    private static String newRandomToken() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
