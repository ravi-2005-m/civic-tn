package com.civictn.platform.auth.service;

import com.civictn.platform.auth.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Service
@Slf4j
public class JwtService {

    @Value("${civic.jwt.secret}") private String secret;
    @Value("${civic.jwt.issuer}") private String issuer;
    @Value("${civic.jwt.access-token-expiry-minutes}") private long accessExpiryMin;

    private SecretKey key;

    @PostConstruct
    void init() {
        byte[] decoded = Base64.getDecoder().decode(secret);
        if (decoded.length < 32) {
            throw new IllegalStateException("civic.jwt.secret must decode to >= 32 bytes (256 bits)");
        }
        this.key = Keys.hmacShaKeyFor(decoded);
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(user.getId()))
                .claims(Map.of(
                        "email", user.getEmail(),
                        "role", user.getRole().name(),
                        "name", user.getName()
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessExpiryMin, ChronoUnit.MINUTES)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public long getAccessExpirySeconds() { return accessExpiryMin * 60; }

    public Claims parseAndValidate(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public boolean isTokenValid(String token) {
        try { parseAndValidate(token); return true; }
        catch (Exception e) { log.debug("Invalid JWT: {}", e.getMessage()); return false; }
    }
}
