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
public class StateStatsDto {

    private Long totalConstituencies;
    private Long totalPosts;
    private Long totalResolved;
    private Double resolutionRatePct;
    private Map<String, Long> byCategoryStatewide;
    private Map<String, Long> byStatusStatewide;
    private List<ConstituencySummary> topConstituencies;
    private List<DayCount> byDay;
}
