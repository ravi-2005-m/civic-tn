package com.civictn.platform.auth.config;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.auth.repository.UserRepository;
import com.civictn.platform.auth.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Extracts and validates the Bearer token on every request and populates the SecurityContext.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }
        String token = header.substring(7);
        if (!jwtService.isTokenValid(token)) {
            chain.doFilter(req, res);
            return;
        }
        try {
            Claims claims = jwtService.parseAndValidate(token);
            Long userId = Long.parseLong(claims.getSubject());
            String role = String.valueOf(claims.get("role"));
            // Join-fetch constituency so the @AuthenticationPrincipal User stays usable
            // outside the Hibernate session (open-in-view=false).
            Optional<User> userOpt = userRepository.findByIdWithConstituency(userId);
            if (userOpt.isPresent()) {
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        userOpt.get(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception e) {
            log.debug("JWT auth failed: {}", e.getMessage());
        }
        chain.doFilter(req, res);
    }
}
