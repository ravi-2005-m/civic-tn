package com.civictn.platform.user.controller;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.post.dto.PostResponse;
import com.civictn.platform.user.dto.UpdateProfileRequest;
import com.civictn.platform.user.dto.UserProfileDto;
import com.civictn.platform.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDto>> me(@AuthenticationPrincipal User user) {
        requireAuth(user);
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(user.getId())));
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateMe(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileRequest body
    ) {
        requireAuth(user);
        return ResponseEntity.ok(ApiResponse.success(
                "Profile updated",
                userService.updateMyProfile(user.getId(), body)
        ));
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserProfileDto>> uploadAvatar(
            @AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file) {
        requireAuth(user);
        UserProfileDto updated = userService.updateAvatar(user.getId(), file);
        return ResponseEntity.ok(ApiResponse.success("Avatar updated", updated));
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@AuthenticationPrincipal User user) {
        requireAuth(user);
        userService.deleteAccount(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Account deleted", null));
    }

    @GetMapping("/me/posts")
    public ResponseEntity<ApiResponse<PageDto<PostResponse>>> myPosts(
            @AuthenticationPrincipal User user,
            Pageable pageable
    ) {
        requireAuth(user);
        return ResponseEntity.ok(ApiResponse.success(userService.getMyPosts(user.getId(), pageable)));
    }

    @GetMapping("/me/bookmarks")
    public ResponseEntity<ApiResponse<PageDto<PostResponse>>> myBookmarks(
            @AuthenticationPrincipal User user,
            Pageable pageable
    ) {
        requireAuth(user);
        return ResponseEntity.ok(ApiResponse.success(userService.getMyBookmarks(user.getId(), pageable)));
    }

    private static void requireAuth(User user) {
        if (user == null) throw ApiException.unauthorized("Authentication required");
    }
}
