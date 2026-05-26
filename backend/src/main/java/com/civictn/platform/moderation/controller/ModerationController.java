package com.civictn.platform.moderation.controller;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.moderation.dto.FlagDto;
import com.civictn.platform.moderation.dto.ResolveFlagRequest;
import com.civictn.platform.moderation.service.ModerationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/moderation")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")
public class ModerationController {

    private final ModerationService moderationService;

    @GetMapping("/queue")
    public ResponseEntity<ApiResponse<PageDto<FlagDto>>> getQueue(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(moderationService.getQueue(pageable)));
    }

    @PatchMapping("/flags/{flagId}")
    public ResponseEntity<ApiResponse<Void>> resolveFlag(
            @PathVariable Long flagId,
            @Valid @RequestBody ResolveFlagRequest body,
            @AuthenticationPrincipal User user
    ) {
        moderationService.resolveFlag(flagId, body.getDecision(), user);
        return ResponseEntity.ok(ApiResponse.success("Flag resolved", null));
    }
}
