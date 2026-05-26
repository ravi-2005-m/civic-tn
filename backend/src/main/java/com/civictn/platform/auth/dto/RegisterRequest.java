package com.civictn.platform.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Email @Size(max = 255)
    private String email;

    @NotBlank @Size(min = 8, max = 100, message = "password must be 8–100 chars")
    private String password;

    @NotBlank @Size(max = 100)
    private String name;

    @NotBlank @Pattern(regexp = "^\\d{10}$", message = "phone must be exactly 10 digits")
    private String phone;

    @NotBlank @Pattern(regexp = "^\\d{6}$", message = "pincode must be exactly 6 digits")
    private String pincode;
}
