package com.civictn.platform.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Patch payload for the authenticated user's profile.
 * Both fields are optional — {@code null} means "no change".
 * Email and constituency are intentionally immutable in v1.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProfileRequest {

    @Size(max = 100)
    private String name;

    @Pattern(regexp = "^\\d{10}$", message = "phone must be 10 digits")
    private String phone;
}
