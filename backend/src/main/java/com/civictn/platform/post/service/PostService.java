package com.civictn.platform.post.service;

import com.civictn.platform.auth.entity.Role;
import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.moderation.service.ProfanityFilterService;
import com.civictn.platform.notification.service.EmailService;
import com.civictn.platform.notification.service.NotificationService;
import com.civictn.platform.post.dto.CreatePostRequest;
import com.civictn.platform.post.dto.PostResponse;
import com.civictn.platform.post.dto.UpdatePostRequest;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.entity.PostCategory;
import com.civictn.platform.post.entity.PostImage;
import com.civictn.platform.post.entity.PostStatus;
import com.civictn.platform.post.entity.PostType;
import com.civictn.platform.post.repository.PostRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PostService {

    private static final int MAX_IMAGES = 3;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final PostRepository postRepository;
    private final EmailService emailService;
    private final ProfanityFilterService profanityFilterService;
    private final NotificationService notificationService;

    public PostResponse create(User user, CreatePostRequest req) {
        if (user.getConstituency() == null) {
            throw ApiException.badRequest("User must be linked to a constituency before posting");
        }

        profanityFilterService.assertClean(req.getTitle());
        profanityFilterService.assertClean(req.getBody());

        boolean anonymous = Boolean.TRUE.equals(req.getAnonymous());

        Post post = Post.builder()
                .user(user)
                .constituency(user.getConstituency())
                .type(req.getType())
                .category(req.getCategory())
                .title(req.getTitle())
                .body(req.getBody())
                .status(PostStatus.OPEN)
                .anonymous(anonymous)
                .upvoteCount(0)
                .commentCount(0)
                .images(new ArrayList<>())
                .build();

        List<String> imageUrls = req.getImageUrls();
        if (imageUrls != null && !imageUrls.isEmpty()) {
            if (imageUrls.size() > MAX_IMAGES) {
                throw ApiException.badRequest("Maximum " + MAX_IMAGES + " images allowed per post");
            }
            for (int i = 0; i < imageUrls.size(); i++) {
                String url = imageUrls.get(i);
                if (url == null || url.isBlank()) continue;
                PostImage img = PostImage.builder()
                        .post(post)
                        .cloudinaryUrl(url)
                        .displayOrder(i)
                        .build();
                post.getImages().add(img);
            }
        }

        Post saved = postRepository.save(post);
        return PostResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PostResponse getById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + id));
        return PostResponse.from(post);
    }

    @Transactional(readOnly = true)
    public PageDto<PostResponse> list(Long constituencyId,
                                      PostStatus status,
                                      PostCategory category,
                                      PostType type,
                                      String q,
                                      String sort,
                                      Pageable pageable) {
        Pageable effective = normalize(pageable, sort);

        final String trimmedQ = (q == null) ? null : q.trim();
        final boolean hasQ = trimmedQ != null && !trimmedQ.isEmpty();

        Specification<Post> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (constituencyId != null) {
                predicates.add(cb.equal(root.get("constituency").get("id"), constituencyId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (hasQ) {
                String pattern = "%" + trimmedQ.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("body")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Post> page = postRepository.findAll(spec, effective);
        return PageDto.from(page, PostResponse::from);
    }

    public PostResponse update(Long postId, User actor, UpdatePostRequest req) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        boolean isOwner = post.getUser() != null
                && actor != null
                && post.getUser().getId() != null
                && post.getUser().getId().equals(actor.getId());
        boolean isAdmin = actor != null && actor.getRole() == com.civictn.platform.auth.entity.Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw ApiException.forbidden("You are not allowed to edit this post");
        }

        profanityFilterService.assertClean(req.getTitle());
        profanityFilterService.assertClean(req.getBody());

        post.setTitle(req.getTitle());
        post.setBody(req.getBody());
        post.setType(req.getType());
        post.setCategory(req.getCategory());
        post.setAnonymous(Boolean.TRUE.equals(req.getAnonymous()));

        // Replace images entirely. The OneToMany has cascade=ALL, orphanRemoval=true.
        if (req.getImageUrls() != null) {
            if (req.getImageUrls().size() > MAX_IMAGES) {
                throw ApiException.badRequest("Maximum " + MAX_IMAGES + " images allowed per post");
            }
            post.getImages().clear();
            for (int i = 0; i < req.getImageUrls().size(); i++) {
                String url = req.getImageUrls().get(i);
                if (url == null || url.isBlank()) continue;
                com.civictn.platform.post.entity.PostImage img =
                    com.civictn.platform.post.entity.PostImage.builder()
                        .post(post)
                        .cloudinaryUrl(url)
                        .displayOrder(i)
                        .build();
                post.getImages().add(img);
            }
        }

        Post saved = postRepository.save(post);
        return PostResponse.from(saved);
    }

    public PostResponse updateStatus(Long postId, PostStatus newStatus, User actingAdmin) {
        if (newStatus == null) {
            throw ApiException.badRequest("Status is required");
        }
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        PostStatus old = post.getStatus();
        if (old == newStatus) {
            return PostResponse.from(post);
        }
        post.setStatus(newStatus);
        Post saved = postRepository.save(post);

        try {
            User owner = saved.getUser();
            if (owner != null && owner.getEmail() != null) {
                emailService.sendPostStatusUpdate(
                        owner.getEmail(),
                        saved.getTitle(),
                        newStatus.name(),
                        saved.getId()
                );
            }
        } catch (Exception e) {
            log.warn("Failed to send post status update email for post {}: {}", saved.getId(), e.getMessage());
        }

        try {
            notificationService.notifyPostStatusChange(saved);
        } catch (Exception e) {
            log.warn("Failed to enqueue in-app notification for post {} status change: {}",
                    saved.getId(), e.getMessage());
        }

        return PostResponse.from(saved);
    }

    public void delete(Long postId, User actor) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        boolean isOwner = post.getUser() != null
                && actor != null
                && post.getUser().getId() != null
                && post.getUser().getId().equals(actor.getId());
        boolean isAdmin = actor != null && actor.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw ApiException.forbidden("You are not allowed to delete this post");
        }

        postRepository.delete(post);
    }

    private Pageable normalize(Pageable pageable, String sortKey) {
        Sort explicit = resolveSort(sortKey);
        if (pageable == null) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE,
                    explicit != null ? explicit : Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        int size = pageable.getPageSize();
        if (size <= 0) size = DEFAULT_PAGE_SIZE;
        if (size > MAX_PAGE_SIZE) size = MAX_PAGE_SIZE;
        // If the caller passed an explicit sort key, it overrides whatever is on the Pageable.
        Sort sort;
        if (explicit != null) {
            sort = explicit;
        } else if (pageable.getSort().isSorted()) {
            sort = pageable.getSort();
        } else {
            sort = Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return PageRequest.of(Math.max(pageable.getPageNumber(), 0), size, sort);
    }

    private Sort resolveSort(String sortKey) {
        if (sortKey == null) return null;
        String key = sortKey.trim().toLowerCase();
        if (key.isEmpty()) return null;
        return switch (key) {
            case "recent" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "upvotes" -> Sort.by(Sort.Direction.DESC, "upvoteCount")
                    .and(Sort.by(Sort.Direction.DESC, "createdAt"));
            case "comments" -> Sort.by(Sort.Direction.DESC, "commentCount")
                    .and(Sort.by(Sort.Direction.DESC, "createdAt"));
            default -> null;
        };
    }
}
