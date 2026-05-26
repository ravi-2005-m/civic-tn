package com.civictn.platform.moderation.dto;

import com.civictn.platform.engagement.entity.Flag;
import com.civictn.platform.engagement.entity.FlagReason;
import com.civictn.platform.engagement.entity.FlagStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FlagDto {

    private Long id;
    private Long postId;
    private String postTitle;
    private Long reporterId;
    private String reporterName;
    private FlagReason reason;
    private FlagStatus status;
    private Instant createdAt;

    public static FlagDto from(Flag flag) {
        return FlagDto.builder()
                .id(flag.getId())
                .postId(flag.getPost() != null ? flag.getPost().getId() : null)
                .postTitle(flag.getPost() != null ? flag.getPost().getTitle() : null)
                .reporterId(flag.getUser() != null ? flag.getUser().getId() : null)
                .reporterName(flag.getUser() != null ? flag.getUser().getName() : null)
                .reason(flag.getReason())
                .status(flag.getStatus())
                .createdAt(flag.getCreatedAt())
                .build();
    }
}
