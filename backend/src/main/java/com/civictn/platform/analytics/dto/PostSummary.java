package com.civictn.platform.analytics.dto;

import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.entity.PostCategory;
import com.civictn.platform.post.entity.PostStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostSummary {

    private Long id;
    private String title;
    private PostCategory category;
    private PostStatus status;
    private Integer upvoteCount;
    private Integer commentCount;

    public static PostSummary from(Post post) {
        return PostSummary.builder()
                .id(post.getId())
                .title(post.getTitle())
                .category(post.getCategory())
                .status(post.getStatus())
                .upvoteCount(post.getUpvoteCount())
                .commentCount(post.getCommentCount())
                .build();
    }
}
