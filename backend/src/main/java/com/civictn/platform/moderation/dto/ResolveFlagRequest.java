package com.civictn.platform.moderation.dto;

import com.civictn.platform.engagement.entity.FlagStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResolveFlagRequest {

    /** Must be APPROVED (post will be deleted) or REJECTED (flag dismissed). */
    @NotNull
    private FlagStatus decision;
}
