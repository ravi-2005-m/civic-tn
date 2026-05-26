package com.civictn.platform.engagement.service;

import com.civictn.platform.auth.entity.Role;
import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.engagement.dto.CommentDto;
import com.civictn.platform.engagement.entity.Comment;
import com.civictn.platform.engagement.repository.CommentRepository;
import com.civictn.platform.moderation.service.ProfanityFilterService;
import com.civictn.platform.notification.service.NotificationService;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CommentService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final ProfanityFilterService profanityFilterService;
    private final NotificationService notificationService;

    public CommentDto add(Long postId, User user, String body) {
        if (body == null || body.isBlank()) {
            throw ApiException.badRequest("Comment body is required");
        }
        profanityFilterService.assertClean(body);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .body(body)
                .build();
        Comment saved = commentRepository.save(comment);

        int newCount = (post.getCommentCount() == null ? 0 : post.getCommentCount()) + 1;
        post.setCommentCount(newCount);
        postRepository.save(post);

        try {
            notificationService.notifyNewComment(post, user);
        } catch (Exception e) {
            log.warn("Failed to enqueue in-app notification for new comment on post {}: {}",
                    post.getId(), e.getMessage());
        }

        return CommentDto.from(saved);
    }

    public void delete(Long commentId, User actor) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> ApiException.notFound("Comment not found: " + commentId));

        boolean isOwner = comment.getUser() != null
                && actor != null
                && comment.getUser().getId() != null
                && comment.getUser().getId().equals(actor.getId());
        boolean isAdmin = actor != null && actor.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw ApiException.forbidden("You are not allowed to delete this comment");
        }

        Post post = comment.getPost();
        commentRepository.delete(comment);

        if (post != null) {
            int newCount = Math.max(0, (post.getCommentCount() == null ? 0 : post.getCommentCount()) - 1);
            post.setCommentCount(newCount);
            postRepository.save(post);
        }
    }

    @Transactional(readOnly = true)
    public PageDto<CommentDto> list(Long postId, Pageable pageable) {
        if (!postRepository.existsById(postId)) {
            throw ApiException.notFound("Post not found: " + postId);
        }
        Pageable effective = normalize(pageable);
        Page<Comment> page = commentRepository.findByPost_IdOrderByCreatedAtAsc(postId, effective);
        return PageDto.from(page, CommentDto::from);
    }

    private Pageable normalize(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by(Sort.Direction.ASC, "createdAt"));
        }
        int size = pageable.getPageSize();
        if (size <= 0) size = DEFAULT_PAGE_SIZE;
        if (size > MAX_PAGE_SIZE) size = MAX_PAGE_SIZE;
        return PageRequest.of(Math.max(pageable.getPageNumber(), 0), size,
                Sort.by(Sort.Direction.ASC, "createdAt"));
    }
}
