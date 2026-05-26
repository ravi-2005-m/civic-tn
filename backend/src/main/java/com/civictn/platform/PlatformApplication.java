package com.civictn.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Civic TN Platform — Spring Boot entry point.
 * Modular monolith hosting auth, constituency, post, engagement, moderation,
 * analytics, notification, admin, user, and common modules.
 */
@SpringBootApplication
public class PlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlatformApplication.class, args);
    }
}
