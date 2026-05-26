package com.civictn.platform.user.service;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.auth.repository.RefreshTokenRepository;
import com.civictn.platform.auth.repository.UserRepository;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.engagement.repository.BookmarkRepository;
import com.civictn.platform.engagement.repository.CommentRepository;
import com.civictn.platform.engagement.repository.FlagRepository;
import com.civictn.platform.engagement.repository.UpvoteRepository;
import com.civictn.platform.notification.repository.NotificationRepository;
import com.civictn.platform.post.dto.PostResponse;
import com.civictn.platform.post.repository.PostRepository;
import com.civictn.platform.post.service.ImageUploadService;
import com.civictn.platform.user.dto.UpdateProfileRequest;
import com.civictn.platform.user.dto.UserProfileDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final ImageUploadService imageUploadService;
    private final UpvoteRepository upvoteRepository;
    private final CommentRepository commentRepository;
    private final FlagRepository flagRepository;
    private final BookmarkRepository bookmarkRepository;
    private final NotificationRepository notificationRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found: " + userId));
        return UserProfileDto.from(user);
    }

    @Transactional(readOnly = true)
    public PageDto<PostResponse> getMyPosts(Long userId, Pageable pageable) {
        return PageDto.from(postRepository.findByUser_Id(userId, pageable), PostResponse::from);
    }

    @Transactional(readOnly = true)
    public PageDto<PostResponse> getMyBookmarks(Long userId, Pageable pageable) {
        return PageDto.from(
                bookmarkRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable),
                b -> PostResponse.from(b.getPost())
        );
    }

    @Transactional
    public UserProfileDto updateMyProfile(Long userId, UpdateProfileRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found: " + userId));

        boolean changed = false;
        if (req.getName() != null && !req.getName().isBlank()) {
            user.setName(req.getName().trim());
            changed = true;
        }
        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            user.setPhone(req.getPhone().trim());
            changed = true;
        }

        if (changed) {
            user = userRepository.save(user);
            log.info("User {} updated profile", userId);
        }
        return UserProfileDto.from(user);
    }

    @Transactional
    public UserProfileDto updateAvatar(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found: " + userId));
        String url = imageUploadService.uploadImage(file);
        user.setAvatarUrl(url);
        User saved = userRepository.save(user);
        log.info("User {} updated avatar -> {}", userId, url);
        return UserProfileDto.from(saved);
    }

    /**
     * GDPR-style hard delete. Removes the user's posts (cascading to images via JPA mapping),
     * comments, upvotes, flags, bookmarks, in-app notifications, and refresh tokens before
     * deleting the user row itself. Order matters because of FK constraints — children first.
     */
    @Transactional
    public void deleteAccount(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw ApiException.notFound("User not found: " + userId);
        }
        log.info("Account deletion requested for user id={}", userId);

        // Order: child rows first because of FK constraints.
        upvoteRepository.deleteByUser_Id(userId);
        commentRepository.deleteByUser_Id(userId);
        flagRepository.deleteByUser_Id(userId);
        bookmarkRepository.deleteByUser_Id(userId);
        notificationRepository.deleteByUserId(userId);
        refreshTokenRepository.deleteByUserId(userId);
        // Posts last (cascades to PostImage already via the entity mapping).
        postRepository.deleteByUser_Id(userId);
        userRepository.deleteById(userId);

        log.info("Account deletion completed for user id={}", userId);
    }
}
