package com.civictn.platform.analytics.controller;

import com.civictn.platform.analytics.dto.ConstituencyStatsDto;
import com.civictn.platform.analytics.dto.StateStatsDto;
import com.civictn.platform.analytics.service.AnalyticsService;
import com.civictn.platform.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/constituency/{id}")
    public ResponseEntity<ApiResponse<ConstituencyStatsDto>> getConstituencyStats(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getConstituencyStats(id)));
    }

    @GetMapping("/state")
    public ResponseEntity<ApiResponse<StateStatsDto>> getStateStats() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getStateStats()));
    }
}
