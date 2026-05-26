package com.civictn.platform.engagement.controller;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.engagement.dto.CommentDto;
import com.civictn.platform.engagement.dto.CreateCommentRequest;
import com.civictn.platform.engagement.dto.FlagPostRequest;
import com.civictn.platform.engagement.dto.UpvoteResponse;
import com.civictn.platform.engagement.entity.Flag;
import com.civictn.platform.engagement.service.BookmarkService;
import com.civictn.platform.engagement.service.CommentService;
import com.civictn.platform.engagement.service.FlagService;
import com.civictn.platform.engagement.service.UpvoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class EngagementController {

    private final UpvoteService upvoteService;
    private final CommentService commentService;
    private final FlagService flagService;
    private final BookmarkService bookmarkService;

    @PostMapping("/{id}/upvote")
    public ResponseEntity<ApiResponse<UpvoteResponse>> toggleUpvote(
            @PathVariable("id") Long postId,
            @AuthenticationPrincipal User user) {
        UpvoteResponse resp = upvoteService.toggle(postId, user);
        return ResponseEntity.ok(ApiResponse.success(resp));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<PageDto<CommentDto>>> listComments(
            @PathVariable("id") Long postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size,
                Sort.by(Sort.Direction.ASC, "createdAt"));
        PageDto<CommentDto> result = commentService.list(postId, pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<CommentDto>> addComment(
            @PathVariable("id") Long postId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateCommentRequest req) {
        CommentDto dto = commentService.add(postId, user, req.getBody());
        return ResponseEntity.ok(ApiResponse.success("Comment added", dto));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal User user) {
        commentService.delete(commentId, user);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted", null));
    }

    @PostMapping("/{id}/flag")
    public ResponseEntity<ApiResponse<Map<String, Object>>> flagPost(
            @PathVariable("id") Long postId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody FlagPostRequest req) {
        Flag flag = flagService.flagPost(postId, user, req.getReason());
        Map<String, Object> body = Map.of(
                "id", flag.getId(),
                "status", flag.getStatus().name(),
                "reason", flag.getReason().name()
        );
        return ResponseEntity.ok(ApiResponse.success("Post flagged", body));
    }

    @PostMapping("/{id}/bookmark")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleBookmark(
            @PathVariable("id") Long postId,
            @AuthenticationPrincipal User user) {
        Map<String, Object> result = bookmarkService.toggle(postId, user);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}/bookmark/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bookmarkStatus(
            @PathVariable("id") Long postId,
            @AuthenticationPrincipal User user) {
        Map<String, Object> result = bookmarkService.status(postId, user);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
