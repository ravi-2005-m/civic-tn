package com.civictn.platform.common.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import com.civictn.platform.common.exception.ApiException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Per-IP token-bucket rate limiter. Auth endpoints get a stricter bucket;
 * everything else uses the default. Buckets are kept in-memory (single-instance MVP).
 */
@Configuration
public class RateLimitConfig {

    @Component
    @Slf4j
    public static class RateLimitFilter extends OncePerRequestFilter {

        @Value("${civic.ratelimit.default-capacity}") private int defaultCapacity;
        @Value("${civic.ratelimit.default-refill-tokens}") private int defaultRefill;
        @Value("${civic.ratelimit.default-refill-period-minutes}") private int defaultPeriod;
        @Value("${civic.ratelimit.auth-capacity}") private int authCapacity;
        @Value("${civic.ratelimit.auth-refill-tokens}") private int authRefill;
        @Value("${civic.ratelimit.auth-refill-period-minutes}") private int authPeriod;

        private final ConcurrentMap<String, Bucket> buckets = new ConcurrentHashMap<>();

        private Bucket resolve(String key, boolean isAuthBucket) {
            return buckets.computeIfAbsent(key, k -> {
                Bandwidth limit = isAuthBucket
                        ? Bandwidth.builder().capacity(authCapacity)
                            .refillIntervally(authRefill, Duration.ofMinutes(authPeriod)).build()
                        : Bandwidth.builder().capacity(defaultCapacity)
                            .refillIntervally(defaultRefill, Duration.ofMinutes(defaultPeriod)).build();
                return Bucket.builder().addLimit(limit).build();
            });
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            String ip = clientIp(req);
            boolean isAuth = req.getRequestURI().contains("/auth/");
            String key = (isAuth ? "AUTH:" : "DEF:") + ip;
            Bucket bucket = resolve(key, isAuth);
            ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
            if (probe.isConsumed()) {
                res.setHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
                chain.doFilter(req, res);
            } else {
                long waitSec = probe.getNanosToWaitForRefill() / 1_000_000_000;
                res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                res.setHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitSec));
                res.setContentType("application/json");
                res.getWriter().write("{\"success\":false,\"message\":\"Too many requests, try again in "
                        + waitSec + "s\"}");
            }
        }

        private static String clientIp(HttpServletRequest req) {
            String xff = req.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
            return req.getRemoteAddr();
        }
    }
}
