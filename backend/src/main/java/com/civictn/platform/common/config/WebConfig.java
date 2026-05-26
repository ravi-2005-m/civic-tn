package com.civictn.platform.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Serves locally-uploaded images. Maps the configured public URL prefix (default /images,
 * which under context-path /api becomes /api/images/**) to the on-disk upload directory.
 * Permitted publicly in SecurityConfig via the same prefix.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${civic.images.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${civic.images.public-url-prefix:/images}")
    private String publicUrlPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + Paths.get(uploadDir).toAbsolutePath().normalize() + "/";
        String pattern = (publicUrlPrefix.startsWith("/") ? publicUrlPrefix : "/" + publicUrlPrefix) + "/**";
        registry.addResourceHandler(pattern)
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}
