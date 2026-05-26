package com.civictn.platform.post.dto;

import com.civictn.platform.post.entity.PostStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePostStatusRequest {

    @NotNull
    private PostStatus status;
}
