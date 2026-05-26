package com.civictn.platform.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConstituencyStatsDto {

    private Long constituencyId;
    private Integer constituencyNumber;
    private String constituencyName;
    private Long totalPosts;
    private Long openCount;
    private Long acknowledgedCount;
    private Long resolvedCount;
    private Long closedCount;
    private Map<String, Long> byCategory;
    private Map<String, Long> byType;
    private List<PostSummary> topPosts;
    private List<DayCount> byDay;
}
