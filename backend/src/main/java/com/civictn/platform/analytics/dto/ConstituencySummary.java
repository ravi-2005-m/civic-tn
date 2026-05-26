package com.civictn.platform.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConstituencySummary {

    private Long id;
    private Integer number;
    private String name;
    private Long totalPosts;
    private Long resolvedCount;
}
