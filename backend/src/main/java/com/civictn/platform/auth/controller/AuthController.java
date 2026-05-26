package com.civictn.platform.auth.controller;

import com.civictn.platform.auth.dto.*;
import com.civictn.platform.auth.entity.User;
import com.civictn.platform.auth.service.AuthService;
import com.civictn.platform.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> register(@Valid @RequestBody RegisterRequest req) {
        UserDto user = authService.register(req);
        return ResponseEntity.ok(ApiResponse.success("Registered. Verify OTP sent to your email.", user));
    }

    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<Void>> sendOtp(@Valid @RequestBody OtpSendRequest req) {
        authService.sendOtp(req.getEmail());
        return ResponseEntity.ok(ApiResponse.success("If the email is registered, an OTP has been sent.", null));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<UserDto>> verifyOtp(@Valid @RequestBody OtpVerifyRequest req) {
        UserDto user = authService.verifyOtp(req);
        return ResponseEntity.ok(ApiResponse.success("Email verified", user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        AuthResponse resp = authService.login(req);
        return ResponseEntity.ok(ApiResponse.success("Login successful", resp));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest req) {
        AuthResponse resp = authService.refresh(req.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal User user) {
        // If the access token expired between the user clicking Logout and the request
        // reaching us, `user` is null. The client is effectively already logged out —
        // return success rather than 500. (Revoking refresh tokens requires the user id;
        // when null, the refresh token will simply expire on its own.)
        if (user != null) {
            authService.logout(user.getId());
        }
        return ResponseEntity.ok(ApiResponse.success("Logged out", null));
    }
}
