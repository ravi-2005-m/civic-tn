package com.civictn.platform.post.controller;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.post.dto.CreatePostRequest;
import com.civictn.platform.post.dto.PostImageDto;
import com.civictn.platform.post.dto.PostResponse;
import com.civictn.platform.post.dto.UpdatePostRequest;
import com.civictn.platform.post.dto.UpdatePostStatusRequest;
import com.civictn.platform.post.entity.PostCategory;
import com.civictn.platform.post.entity.PostStatus;
import com.civictn.platform.post.entity.PostType;
import com.civictn.platform.post.service.ImageUploadService;
import com.civictn.platform.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final ImageUploadService imageUploadService;

    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreatePostRequest req) {
        PostResponse resp = postService.create(user, req);
        return ResponseEntity.ok(ApiResponse.success("Post created", resp));
    }

    @PostMapping("/upload-image")
    public ResponseEntity<ApiResponse<PostImageDto>> uploadImage(
            @AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file) {
        String url = imageUploadService.uploadImage(file);
        PostImageDto dto = PostImageDto.builder()
                .id(null)
                .url(url)
                .displayOrder(0)
                .build();
        return ResponseEntity.ok(ApiResponse.success("Image uploaded", dto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageDto<PostResponse>>> list(
            @RequestParam(required = false) Long constituencyId,
            @RequestParam(required = false) PostStatus status,
            @RequestParam(required = false) PostCategory category,
            @RequestParam(required = false) PostType type,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size,
                Sort.by(Sort.Direction.DESC, "createdAt"));
        PageDto<PostResponse> result =
                postService.list(constituencyId, status, category, type, q, sort, pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(postService.getById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> update(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdatePostRequest req) {
        PostResponse updated = postService.update(id, user, req);
        return ResponseEntity.ok(ApiResponse.success("Updated", updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MODERATOR')")
    public ResponseEntity<ApiResponse<PostResponse>> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdatePostStatusRequest req) {
        PostResponse resp = postService.updateStatus(id, req.getStatus(), user);
        return ResponseEntity.ok(ApiResponse.success("Status updated", resp));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        postService.delete(id, user);
        return ResponseEntity.ok(ApiResponse.success("Post deleted", null));
    }
}
