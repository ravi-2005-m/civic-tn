package com.civictn.platform.engagement.service;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.engagement.entity.Bookmark;
import com.civictn.platform.engagement.repository.BookmarkRepository;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final PostRepository postRepository;

    /** Toggle bookmark state for the user on this post. Idempotent. */
    public Map<String, Object> toggle(Long postId, User user) {
        if (user == null) {
            throw ApiException.unauthorized("Authentication required");
        }
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        Optional<Bookmark> existing = bookmarkRepository.findByPost_IdAndUser_Id(postId, user.getId());
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            return Map.of("bookmarked", false);
        }
        try {
            Bookmark b = Bookmark.builder()
                    .post(post)
                    .user(user)
                    .build();
            bookmarkRepository.save(b);
        } catch (DataIntegrityViolationException e) {
            // Race: another thread inserted the same bookmark — treat as already-bookmarked.
            log.debug("Bookmark race for post={} user={}", postId, user.getId());
            return Map.of("bookmarked", true);
        }
        return Map.of("bookmarked", true);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> status(Long postId, User user) {
        if (user == null) {
            return Map.of("bookmarked", false);
        }
        boolean bookmarked = bookmarkRepository.existsByPost_IdAndUser_Id(postId, user.getId());
        return Map.of("bookmarked", bookmarked);
    }
}
