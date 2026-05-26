package com.civictn.platform.engagement.dto;

import com.civictn.platform.engagement.entity.FlagReason;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FlagPostRequest {

    @NotNull
    private FlagReason reason;
}
