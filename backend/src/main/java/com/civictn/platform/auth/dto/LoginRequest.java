package com.civictn.platform.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank @Email
    private String email;

    @NotBlank
    private String password;

    /** Optional. If true, server issues a longer-lived refresh token (90 days). */
    private Boolean rememberMe;
}
