package com.civictn.platform.engagement.service;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.engagement.entity.Flag;
import com.civictn.platform.engagement.entity.FlagReason;
import com.civictn.platform.engagement.entity.FlagStatus;
import com.civictn.platform.engagement.repository.FlagRepository;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FlagService {

    private final FlagRepository flagRepository;
    private final PostRepository postRepository;

    public Flag flagPost(Long postId, User user, FlagReason reason) {
        if (reason == null) {
            throw ApiException.badRequest("Flag reason is required");
        }
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        Optional<Flag> existing = flagRepository
                .findFirstByPost_IdAndUser_IdAndStatus(postId, user.getId(), FlagStatus.PENDING);
        if (existing.isPresent()) {
            return existing.get();
        }

        Flag flag = Flag.builder()
                .post(post)
                .user(user)
                .reason(reason)
                .status(FlagStatus.PENDING)
                .build();
        return flagRepository.save(flag);
    }
}
