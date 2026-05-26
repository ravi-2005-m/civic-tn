package com.civictn.platform.engagement.dto;

import com.civictn.platform.engagement.entity.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentDto {

    private Long id;
    private String body;
    private Long authorId;
    private String authorName;
    private Instant createdAt;

    public static CommentDto from(Comment c) {
        return CommentDto.builder()
                .id(c.getId())
                .body(c.getBody())
                .authorId(c.getUser() != null ? c.getUser().getId() : null)
                .authorName(c.getUser() != null ? c.getUser().getName() : null)
                .createdAt(c.getCreatedAt())
                .build();
    }
}
