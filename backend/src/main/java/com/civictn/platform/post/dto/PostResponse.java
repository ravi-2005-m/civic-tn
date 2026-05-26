package com.civictn.platform.post.dto;

import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.entity.PostCategory;
import com.civictn.platform.post.entity.PostStatus;
import com.civictn.platform.post.entity.PostType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostResponse {

    private Long id;
    private PostType type;
    private PostCategory category;
    private String title;
    private String body;
    private PostStatus status;
    private Boolean anonymous;
    private Integer upvoteCount;
    private Integer commentCount;
    private Instant createdAt;
    private Instant updatedAt;
    private String authorName;
    private Long authorId;
    private Long constituencyId;
    private String constituencyName;
    private Integer constituencyNumber;
    private List<PostImageDto> images;

    public static PostResponse from(Post post) {
        boolean anon = Boolean.TRUE.equals(post.getAnonymous());
        return PostResponse.builder()
                .id(post.getId())
                .type(post.getType())
                .category(post.getCategory())
                .title(post.getTitle())
                .body(post.getBody())
                .status(post.getStatus())
                .anonymous(anon)
                .upvoteCount(post.getUpvoteCount())
                .commentCount(post.getCommentCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .authorName(anon ? null : (post.getUser() != null ? post.getUser().getName() : null))
                .authorId(anon ? null : (post.getUser() != null ? post.getUser().getId() : null))
                .constituencyId(post.getConstituency() != null ? post.getConstituency().getId() : null)
                .constituencyName(post.getConstituency() != null ? post.getConstituency().getName() : null)
                .constituencyNumber(post.getConstituency() != null ? post.getConstituency().getNumber() : null)
                .images(post.getImages() == null ? List.of() :
                        post.getImages().stream().map(PostImageDto::from).toList())
                .build();
    }
}
