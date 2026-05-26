package com.civictn.platform.notification.controller;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.notification.dto.NotificationDto;
import com.civictn.platform.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users/me/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageDto<NotificationDto>>> list(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        requireAuth(user);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);
        return ResponseEntity.ok(ApiResponse.success(notificationService.list(user.getId(), pageable)));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> unreadCount(
            @AuthenticationPrincipal User user) {
        requireAuth(user);
        return ResponseEntity.ok(ApiResponse.success(notificationService.unreadCount(user.getId())));
    }

    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllRead(
            @AuthenticationPrincipal User user) {
        requireAuth(user);
        int updated = notificationService.markAllRead(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Marked as read", Map.of("updated", updated)));
    }

    private static void requireAuth(User user) {
        if (user == null) throw ApiException.unauthorized("Authentication required");
    }
}
