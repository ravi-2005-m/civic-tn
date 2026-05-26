package com.civictn.platform.notification.service;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.notification.dto.NotificationDto;
import com.civictn.platform.notification.entity.Notification;
import com.civictn.platform.notification.entity.NotificationType;
import com.civictn.platform.notification.repository.NotificationRepository;
import com.civictn.platform.post.entity.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * In-app notification facade. Sibling to EmailService — handles bell-icon items only.
 * Failures here must never break the upstream business operation; callers wrap calls in
 * try/catch but we also swallow internally for defence in depth.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public Notification create(Long userId, NotificationType type, String title, String body, String link) {
        if (userId == null || type == null || title == null) {
            log.warn("Skipping notification create — missing fields user={} type={} title={}", userId, type, title);
            return null;
        }
        try {
            Notification n = Notification.builder()
                    .userId(userId)
                    .type(type)
                    .title(title)
                    .body(body)
                    .link(link)
                    .read(false)
                    .build();
            return notificationRepository.save(n);
        } catch (Exception e) {
            log.warn("Failed to persist notification for user {}: {}", userId, e.getMessage());
            return null;
        }
    }

    /** Notify a post's owner that the status changed (admin action). */
    public void notifyPostStatusChange(Post post) {
        if (post == null) return;
        User owner = post.getUser();
        if (owner == null || owner.getId() == null) return;
        String title = "Status updated";
        String body = "Your post \"" + truncate(post.getTitle(), 80) + "\" is now " + post.getStatus().name();
        String link = "/posts/" + post.getId();
        create(owner.getId(), NotificationType.STATUS_CHANGE, title, body, link);
    }

    /** Notify a post's owner that someone (other than themselves) commented. */
    public void notifyNewComment(Post post, User commenter) {
        if (post == null) return;
        User owner = post.getUser();
        if (owner == null || owner.getId() == null) return;
        // Don't notify owners about their own comments.
        if (commenter != null && commenter.getId() != null && commenter.getId().equals(owner.getId())) return;
        String commenterName = commenter == null ? "Someone" : commenter.getName();
        String title = "New comment";
        String body = (commenterName == null ? "Someone" : commenterName)
                + " commented on your post \"" + truncate(post.getTitle(), 80) + "\"";
        String link = "/posts/" + post.getId();
        create(owner.getId(), NotificationType.NEW_COMMENT, title, body, link);
    }

    @Transactional(readOnly = true)
    public PageDto<NotificationDto> list(Long userId, Pageable pageable) {
        return PageDto.from(notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable),
                NotificationDto::from);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> unreadCount(Long userId) {
        return Map.of("count", notificationRepository.countByUserIdAndReadFalse(userId));
    }

    public int markAllRead(Long userId) {
        return notificationRepository.markAllRead(userId);
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }
}
