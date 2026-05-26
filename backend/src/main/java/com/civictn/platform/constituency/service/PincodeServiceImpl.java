package com.civictn.platform.constituency.service;

import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.constituency.dto.PincodeLookupResponse;
import com.civictn.platform.constituency.entity.Constituency;
import com.civictn.platform.constituency.entity.Pincode;
import com.civictn.platform.constituency.repository.ConstituencyRepository;
import com.civictn.platform.constituency.repository.PincodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Resolves a pincode to a {@link Constituency}.
 *
 * <p>Strategy:
 * <ol>
 *   <li>Look up the local {@code pincodes} table (fast path — seeded + any cached lookups).</li>
 *   <li>If not found, call {@link PostalPincodeApiClient postalpincode.in}.</li>
 *   <li>If the API confirms the pincode is in Tamil Nadu, find any constituency in that district
 *       and cache the mapping for future lookups.</li>
 *   <li>If neither path yields a constituency, return {@link Optional#empty()}.</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PincodeServiceImpl implements PincodeService {

    private static final String STATE_TAMIL_NADU = "Tamil Nadu";

    private final PincodeRepository pincodeRepository;
    private final ConstituencyRepository constituencyRepository;
    private final PostalPincodeApiClient postalPincodeApiClient;

    @Override
    @Transactional
    public Optional<Constituency> resolveConstituencyByPincode(String pincode) {
        if (pincode == null || pincode.isBlank()) return Optional.empty();
        String normalized = pincode.trim();

        // Fast path: local DB
        Optional<Pincode> local = pincodeRepository.findById(normalized);
        if (local.isPresent() && local.get().getConstituency() != null) {
            return Optional.of(local.get().getConstituency());
        }

        // Fallback: postalpincode.in
        Optional<PostalPincodeApiClient.PincodeInfo> info = postalPincodeApiClient.lookup(normalized);
        if (info.isEmpty()) {
            log.info("Pincode {} not resolvable via postalpincode.in", normalized);
            return Optional.empty();
        }
        if (!STATE_TAMIL_NADU.equalsIgnoreCase(info.get().state())) {
            log.info("Pincode {} resolved to state '{}', not Tamil Nadu — rejecting",
                    normalized, info.get().state());
            return Optional.empty();
        }

        String district = info.get().district();
        Optional<Constituency> constituency = constituencyRepository
                .findFirstByDistrictContainingIgnoreCaseOrderByNumberAsc(district);

        if (constituency.isEmpty()) {
            // Try with the first word — handles "Kanchipuram District" vs "Kanchipuram" etc.
            String firstWord = district.split("\\s+")[0];
            if (!firstWord.equalsIgnoreCase(district)) {
                constituency = constituencyRepository
                        .findFirstByDistrictContainingIgnoreCaseOrderByNumberAsc(firstWord);
            }
        }

        if (constituency.isEmpty()) {
            log.warn("Pincode {} resolved to TN district '{}' but no matching constituency in seed",
                    normalized, district);
            return Optional.empty();
        }

        // Cache the new mapping so future lookups skip the API call.
        try {
            Pincode entity = Pincode.builder()
                    .pincode(normalized)
                    .constituency(constituency.get())
                    .district(district)
                    .build();
            pincodeRepository.save(entity);
            log.info("Cached pincode {} → constituency #{} ({}) district='{}'",
                    normalized, constituency.get().getNumber(), constituency.get().getName(), district);
        } catch (Exception cacheEx) {
            // If the cache insert races with a concurrent registration, the unique PK will fail.
            // That's harmless — we still return the right constituency.
            log.debug("Pincode cache insert failed for {} (likely race): {}", normalized, cacheEx.getMessage());
        }

        return constituency;
    }

    @Transactional(readOnly = true)
    public PincodeLookupResponse lookup(String pincode) {
        if (pincode == null || pincode.isBlank()) {
            throw ApiException.badRequest("Pincode is required");
        }
        Constituency c = resolveConstituencyByPincode(pincode)
                .orElseThrow(() -> ApiException.notFound(
                        "Pincode " + pincode + " is not mapped to a Tamil Nadu constituency"));
        String district = pincodeRepository.findById(pincode.trim())
                .map(Pincode::getDistrict)
                .orElse(c.getDistrict());
        return PincodeLookupResponse.builder()
                .pincode(pincode.trim())
                .constituencyId(c.getId())
                .constituencyNumber(c.getNumber())
                .constituencyName(c.getName())
                .district(district)
                .build();
    }
}
