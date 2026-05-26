package com.civictn.platform.moderation.service;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.engagement.entity.Flag;
import com.civictn.platform.engagement.entity.FlagStatus;
import com.civictn.platform.engagement.repository.FlagRepository;
import com.civictn.platform.moderation.dto.FlagDto;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ModerationService {

    private final FlagRepository flagRepository;
    private final PostRepository postRepository;

    /**
     * Returns paginated list of flags currently awaiting moderator review.
     */
    @Transactional(readOnly = true)
    public PageDto<FlagDto> getQueue(Pageable pageable) {
        Page<Flag> page = flagRepository.findByStatus(FlagStatus.PENDING, pageable);
        return PageDto.from(page, FlagDto::from);
    }

    /**
     * Resolves a pending flag with the supplied decision.
     * If {@code decision == APPROVED}, the associated post is deleted (JPA cascade removes images, upvotes, comments).
     */
    @Transactional
    public void resolveFlag(Long flagId, FlagStatus decision, User moderator) {
        if (decision != FlagStatus.APPROVED && decision != FlagStatus.REJECTED) {
            throw ApiException.badRequest("Decision must be APPROVED or REJECTED");
        }
        Flag flag = flagRepository.findById(flagId)
                .orElseThrow(() -> ApiException.notFound("Flag not found: " + flagId));

        if (flag.getStatus() != FlagStatus.PENDING) {
            throw ApiException.conflict("Flag is not pending; current status=" + flag.getStatus());
        }

        flag.setStatus(decision);
        flagRepository.save(flag);

        if (decision == FlagStatus.APPROVED) {
            Post post = flag.getPost();
            if (post != null) {
                Long postId = post.getId();
                postRepository.delete(post);
                log.info("Moderation: flag {} approved by user {} -> post {} deleted", flagId,
                        moderator != null ? moderator.getId() : null, postId);
            } else {
                log.warn("Moderation: flag {} approved but had no associated post", flagId);
            }
        } else {
            log.info("Moderation: flag {} rejected by user {}", flagId,
                    moderator != null ? moderator.getId() : null);
        }
    }
}
