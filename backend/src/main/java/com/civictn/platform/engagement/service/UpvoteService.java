package com.civictn.platform.engagement.service;

import com.civictn.platform.auth.entity.User;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.engagement.dto.UpvoteResponse;
import com.civictn.platform.engagement.entity.Upvote;
import com.civictn.platform.engagement.repository.UpvoteRepository;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpvoteService {

    private final UpvoteRepository upvoteRepository;
    private final PostRepository postRepository;

    public UpvoteResponse toggle(Long postId, User user) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("Post not found: " + postId));

        Optional<Upvote> existing = upvoteRepository.findByPost_IdAndUser_Id(postId, user.getId());

        boolean upvoted;
        if (existing.isPresent()) {
            upvoteRepository.delete(existing.get());
            int newCount = Math.max(0, (post.getUpvoteCount() == null ? 0 : post.getUpvoteCount()) - 1);
            post.setUpvoteCount(newCount);
            postRepository.save(post);
            upvoted = false;
        } else {
            try {
                Upvote uv = Upvote.builder()
                        .post(post)
                        .user(user)
                        .build();
                upvoteRepository.save(uv);
            } catch (DataIntegrityViolationException e) {
                // Race condition: another thread inserted same upvote — treat as already upvoted.
                long count = upvoteRepository.countByPost_Id(postId);
                post.setUpvoteCount((int) count);
                postRepository.save(post);
                return UpvoteResponse.builder().upvoted(true).count(count).build();
            }
            int newCount = (post.getUpvoteCount() == null ? 0 : post.getUpvoteCount()) + 1;
            post.setUpvoteCount(newCount);
            postRepository.save(post);
            upvoted = true;
        }

        long count = upvoteRepository.countByPost_Id(postId);
        return UpvoteResponse.builder().upvoted(upvoted).count(count).build();
    }
}
