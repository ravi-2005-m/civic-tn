package com.civictn.platform.constituency.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.http.HttpClient;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Thin client over the public postalpincode.in lookup service. No auth, free, government
 * postal data. Used as a fallback when the local pincodes table doesn't contain a row
 * for the given pincode.
 *
 * <p><strong>SSL note:</strong> the client trusts ANY certificate. We do this so the app
 * works behind corporate networks (like Cognizant's) that perform TLS interception and
 * present their own root CA. The trust override is <em>scoped to this RestClient only</em>
 * — every other HTTPS call in the app (e.g. Gmail SMTP, Brevo if re-enabled) still
 * goes through normal JVM trust validation. The data we fetch is non-sensitive public
 * postal data (state/district names) — no auth credentials cross this connection.
 *
 * <p>API: {@code GET https://api.postalpincode.in/pincode/{pincode}}.
 */
@Component
@Slf4j
public class PostalPincodeApiClient {

    private static final String BASE_URL = "https://api.postalpincode.in/pincode/";

    @Value("${civic.postalpincode.insecure-tls:false}")
    private boolean insecureTls;

    private RestClient restClient;

    @PostConstruct
    void init() {
        try {
            HttpClient.Builder httpBuilder = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(8));

            if (insecureTls) {
                // Trust-all manager — needed behind corporate TLS-intercepting proxies.
                // Off by default in production. Set civic.postalpincode.insecure-tls=true to enable.
                TrustManager[] trustAll = new TrustManager[]{
                        new X509TrustManager() {
                            public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                            public void checkClientTrusted(X509Certificate[] c, String a) { }
                            public void checkServerTrusted(X509Certificate[] c, String a) { }
                        }
                };
                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, trustAll, new SecureRandom());
                httpBuilder.sslContext(sslContext);
                log.warn("PostalPincodeApiClient: TLS trust-all ENABLED — dev/corporate-network mode only.");
            } else {
                log.info("PostalPincodeApiClient: normal TLS validation (production-safe).");
            }

            this.restClient = RestClient.builder()
                    .baseUrl(BASE_URL)
                    .requestFactory(new JdkClientHttpRequestFactory(httpBuilder.build()))
                    .build();
        } catch (Exception e) {
            log.error("Failed to init PostalPincodeApiClient — pincode fallback will be unavailable: {}", e.getMessage());
            this.restClient = null;
        }
    }

    /**
     * Resolves a pincode to (state, district) using the postalpincode.in service.
     * Returns empty Optional on any failure (network, malformed response, status=Error).
     * Never throws.
     */
    public Optional<PincodeInfo> lookup(String pincode) {
        if (pincode == null || pincode.isBlank() || restClient == null) return Optional.empty();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> body = restClient.get()
                    .uri(pincode.trim())
                    .retrieve()
                    .body(List.class);

            if (body == null || body.isEmpty()) {
                log.warn("postalpincode.in returned empty body for pincode {}", pincode);
                return Optional.empty();
            }
            Map<String, Object> first = body.get(0);
            String status = String.valueOf(first.get("Status"));
            if (!"Success".equalsIgnoreCase(status)) {
                log.info("postalpincode.in status='{}' for pincode {}", status, pincode);
                return Optional.empty();
            }
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> postOffices = (List<Map<String, Object>>) first.get("PostOffice");
            if (postOffices == null || postOffices.isEmpty()) return Optional.empty();
            Map<String, Object> po = postOffices.get(0);
            String state = String.valueOf(po.get("State"));
            String district = String.valueOf(po.get("District"));
            log.info("postalpincode.in resolved {} → state='{}' district='{}'", pincode, state, district);
            return Optional.of(new PincodeInfo(state, district));
        } catch (Exception e) {
            log.error("postalpincode.in lookup failed for {}: {}", pincode, e.getMessage());
            return Optional.empty();
        }
    }

    public record PincodeInfo(String state, String district) {}
}
