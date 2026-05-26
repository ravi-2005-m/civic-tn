package com.civictn.platform.post.service;

import com.civictn.platform.common.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Local-filesystem image upload. No third-party dependency. Files are written under
 * {@code civic.images.upload-dir} and served back via the WebConfig static resource handler
 * at {@code /api/images/**}.
 */
@Service
@Slf4j
public class ImageUploadService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp"
    );
    private static final Set<String> ALLOWED_EXTS = Set.of("jpg", "jpeg", "png", "webp");
    private static final long MAX_BYTES = 5L * 1024L * 1024L; // 5 MB

    @Value("${civic.images.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${civic.images.public-url-prefix:/images}")
    private String publicUrlPrefix;

    private Path uploadRoot;

    @PostConstruct
    void init() throws IOException {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadRoot);
        log.info("Image upload dir: {}", uploadRoot);
    }

    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("File is empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw ApiException.badRequest("Unsupported file type. Allowed: jpeg, png, webp");
        }
        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badRequest("File too large. Max 5MB");
        }

        String ext = resolveExtension(file.getOriginalFilename(), contentType);
        String storedName = UUID.randomUUID() + "." + ext;
        Path target = uploadRoot.resolve(storedName).normalize();
        if (!target.startsWith(uploadRoot)) {
            // defence-in-depth — should be impossible since the name is a UUID
            throw ApiException.badRequest("Invalid filename");
        }

        try (var in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to save uploaded image", e);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Image upload failed", e);
        }

        // Returned URL is relative to the API context-path (/api). The web layer appends /api
        // automatically when prefixed in WebConfig. We return the absolute path under /api so the
        // frontend can render it directly via <img src="...">.
        String publicUrl = publicUrlPrefix + "/" + storedName;
        log.info("Saved image {} ({} bytes) -> {}", storedName, file.getSize(), publicUrl);
        return publicUrl;
    }

    private static String resolveExtension(String filename, String contentType) {
        if (filename != null && filename.contains(".")) {
            String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
            if (ALLOWED_EXTS.contains(ext)) return ext;
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
    }
}
