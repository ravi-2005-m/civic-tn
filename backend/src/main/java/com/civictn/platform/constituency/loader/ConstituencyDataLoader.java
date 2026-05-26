package com.civictn.platform.constituency.loader;

import com.civictn.platform.constituency.entity.Constituency;
import com.civictn.platform.constituency.entity.Mla;
import com.civictn.platform.constituency.entity.Pincode;
import com.civictn.platform.constituency.repository.ConstituencyRepository;
import com.civictn.platform.constituency.repository.MlaRepository;
import com.civictn.platform.constituency.repository.PincodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConstituencyDataLoader implements ApplicationRunner {

    private static final int EXPECTED_CONSTITUENCIES = 234;

    private final ConstituencyRepository constituencyRepository;
    private final MlaRepository mlaRepository;
    private final PincodeRepository pincodeRepository;
    private final ResourceLoader resourceLoader;

    @Value("${civic.seed.enabled:true}")
    private boolean seedEnabled;

    @Value("${civic.seed.constituencies-path}")
    private String constituenciesPath;

    @Value("${civic.seed.mlas-path}")
    private String mlasPath;

    @Value("${civic.seed.pincodes-path}")
    private String pincodesPath;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            log.info("Seed loader disabled (civic.seed.enabled=false). Skipping.");
            return;
        }
        long existing = constituencyRepository.count();
        if (existing >= EXPECTED_CONSTITUENCIES) {
            log.info("Constituency seed skipped: already have {} constituencies (>= {}).", existing, EXPECTED_CONSTITUENCIES);
            return;
        }

        log.info("Starting constituency seed load (existing count={}).", existing);
        Map<Integer, Constituency> byNumber = loadConstituencies();
        loadMlas(byNumber);
        loadPincodes(byNumber);
        log.info("Constituency seed load complete.");
    }

    private Map<Integer, Constituency> loadConstituencies() {
        Map<Integer, Constituency> byNumber = new HashMap<>();
        Resource res = resourceLoader.getResource(constituenciesPath);
        if (!res.exists()) {
            log.warn("Constituencies seed file not found: {}", constituenciesPath);
            return byNumber;
        }

        int created = 0;
        int skipped = 0;
        CSVFormat fmt = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setIgnoreSurroundingSpaces(true)
                .setCommentMarker('#')
                .setTrim(true)
                .build();

        try (Reader reader = new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, fmt)) {

            for (CSVRecord rec : parser) {
                Integer number = parseInt(rec.get("number"));
                if (number == null) {
                    log.warn("Skipping constituency row with invalid number: {}", rec.toString());
                    continue;
                }
                if (constituencyRepository.existsByNumber(number)) {
                    constituencyRepository.findByNumber(number).ifPresent(c -> byNumber.put(number, c));
                    skipped++;
                    continue;
                }
                Constituency c = Constituency.builder()
                        .number(number)
                        .name(rec.get("name"))
                        .nameTamil(rec.get("name_tamil"))
                        .district(rec.get("district"))
                        .region(rec.get("region"))
                        .build();
                c = constituencyRepository.save(c);
                byNumber.put(number, c);
                created++;
            }
            log.info("Constituencies loaded: created={}, skipped(existing)={}", created, skipped);
        } catch (Exception e) {
            log.error("Failed to load constituencies from {}: {}", constituenciesPath, e.getMessage(), e);
        }
        return byNumber;
    }

    private void loadMlas(Map<Integer, Constituency> byNumber) {
        Resource res = resourceLoader.getResource(mlasPath);
        if (!res.exists()) {
            log.warn("MLAs seed file not found: {}", mlasPath);
            return;
        }

        int created = 0;
        int skipped = 0;
        CSVFormat fmt = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setIgnoreSurroundingSpaces(true)
                .setCommentMarker('#')
                .setTrim(true)
                .build();

        try (Reader reader = new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, fmt)) {

            for (CSVRecord rec : parser) {
                Integer cNum = parseInt(rec.get("constituency_number"));
                if (cNum == null) {
                    log.warn("Skipping MLA row with invalid constituency_number: {}", rec.toString());
                    continue;
                }
                Constituency c = byNumber.get(cNum);
                if (c == null) {
                    c = constituencyRepository.findByNumber(cNum).orElse(null);
                }
                if (c == null) {
                    log.warn("MLA row references unknown constituency number {}: skipping.", cNum);
                    continue;
                }

                if (mlaRepository.findByConstituency_Id(c.getId()).isPresent()) {
                    skipped++;
                    continue;
                }

                LocalDate termStart = parseDate(rec.get("term_start"));
                String photoUrl = rec.isMapped("photo_url") ? rec.get("photo_url") : null;
                if (photoUrl != null && photoUrl.isBlank()) photoUrl = null;

                Mla mla = Mla.builder()
                        .name(rec.get("name"))
                        .nameTamil(rec.get("name_tamil"))
                        .party(rec.get("party"))
                        .constituency(c)
                        .termStart(termStart)
                        .photoUrl(photoUrl)
                        .build();
                mla = mlaRepository.save(mla);

                // Link as current MLA on constituency
                c.setCurrentMla(mla);
                constituencyRepository.save(c);
                created++;
            }
            log.info("MLAs loaded: created={}, skipped(existing)={}", created, skipped);
        } catch (Exception e) {
            log.error("Failed to load MLAs from {}: {}", mlasPath, e.getMessage(), e);
        }
    }

    private void loadPincodes(Map<Integer, Constituency> byNumber) {
        Resource res = resourceLoader.getResource(pincodesPath);
        if (!res.exists()) {
            log.warn("Pincodes seed file not found: {}", pincodesPath);
            return;
        }

        int created = 0;
        int skipped = 0;
        CSVFormat fmt = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setIgnoreSurroundingSpaces(true)
                .setCommentMarker('#')
                .setTrim(true)
                .build();

        try (Reader reader = new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, fmt)) {

            for (CSVRecord rec : parser) {
                String pin = rec.get("pincode");
                if (pin == null || pin.isBlank()) continue;
                pin = pin.trim();

                Integer cNum = parseInt(rec.get("constituency_number"));
                if (cNum == null) {
                    log.warn("Skipping pincode row {} with invalid constituency_number.", pin);
                    continue;
                }
                Constituency c = byNumber.get(cNum);
                if (c == null) {
                    c = constituencyRepository.findByNumber(cNum).orElse(null);
                }
                if (c == null) {
                    log.warn("Pincode {} references unknown constituency number {}: skipping.", pin, cNum);
                    continue;
                }

                if (pincodeRepository.existsById(pin)) {
                    skipped++;
                    continue;
                }

                Pincode p = Pincode.builder()
                        .pincode(pin)
                        .constituency(c)
                        .district(rec.isMapped("district") ? rec.get("district") : null)
                        .build();
                pincodeRepository.save(p);
                created++;
            }
            log.info("Pincodes loaded: created={}, skipped(existing)={}", created, skipped);
        } catch (Exception e) {
            log.error("Failed to load pincodes from {}: {}", pincodesPath, e.getMessage(), e);
        }
    }

    private static Integer parseInt(String s) {
        if (s == null) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
