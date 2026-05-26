package com.civictn.platform.analytics.service;

import com.civictn.platform.analytics.dto.ConstituencyStatsDto;
import com.civictn.platform.analytics.dto.ConstituencySummary;
import com.civictn.platform.analytics.dto.DayCount;
import com.civictn.platform.analytics.dto.PostSummary;
import com.civictn.platform.analytics.dto.StateStatsDto;
import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.constituency.entity.Constituency;
import com.civictn.platform.constituency.repository.ConstituencyRepository;
import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.entity.PostStatus;
import com.civictn.platform.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private static final int TREND_LOOKBACK_DAYS = 30;

    private final PostRepository postRepository;
    private final ConstituencyRepository constituencyRepository;

    private static Instant trendCutoff() {
        return Instant.now().minus(TREND_LOOKBACK_DAYS, ChronoUnit.DAYS);
    }

    private static List<DayCount> toDayCounts(List<Object[]> rows) {
        return rows.stream().map(row -> {
            // First column comes back as java.sql.Date for native MySQL query.
            String day = row[0] == null ? null : row[0].toString();
            long count = row[1] == null ? 0L : ((Number) row[1]).longValue();
            return new DayCount(day, count);
        }).toList();
    }

    /**
     * Aggregates post counts and top-engaged posts for a single constituency.
     */
    @Transactional(readOnly = true)
    public ConstituencyStatsDto getConstituencyStats(Long constituencyId) {
        Constituency c = constituencyRepository.findById(constituencyId)
                .orElseThrow(() -> ApiException.notFound("Constituency not found: " + constituencyId));

        long total = postRepository.countByConstituency_Id(constituencyId);
        long open = postRepository.countByConstituency_IdAndStatus(constituencyId, PostStatus.OPEN);
        long ack = postRepository.countByConstituency_IdAndStatus(constituencyId, PostStatus.ACKNOWLEDGED);
        long resolved = postRepository.countByConstituency_IdAndStatus(constituencyId, PostStatus.RESOLVED);
        long closed = postRepository.countByConstituency_IdAndStatus(constituencyId, PostStatus.CLOSED);

        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (Object[] row : postRepository.countByCategoryForConstituency(constituencyId)) {
            byCategory.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        Map<String, Long> byType = new LinkedHashMap<>();
        for (Object[] row : postRepository.countByTypeForConstituency(constituencyId)) {
            byType.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        List<PostSummary> topPosts = postRepository
                .findTop5ByConstituency_IdOrderByUpvoteCountDesc(constituencyId)
                .stream()
                .map(PostSummary::from)
                .toList();

        List<DayCount> byDay = toDayCounts(
                postRepository.countByDayForConstituency(constituencyId, trendCutoff()));

        return ConstituencyStatsDto.builder()
                .constituencyId(c.getId())
                .constituencyNumber(c.getNumber())
                .constituencyName(c.getName())
                .totalPosts(total)
                .openCount(open)
                .acknowledgedCount(ack)
                .resolvedCount(resolved)
                .closedCount(closed)
                .byCategory(byCategory)
                .byType(byType)
                .topPosts(topPosts)
                .byDay(byDay)
                .build();
    }

    /**
     * Aggregates statewide post statistics across all constituencies.
     */
    @Transactional(readOnly = true)
    public StateStatsDto getStateStats() {
        long totalConstituencies = constituencyRepository.count();
        long totalPosts = postRepository.count();
        long totalResolved = postRepository.countByStatus(PostStatus.RESOLVED);

        double resolutionRatePct = totalPosts == 0
                ? 0.0
                : Math.round((totalResolved * 10000.0) / totalPosts) / 100.0;

        Map<String, Long> byCategoryStatewide = new LinkedHashMap<>();
        for (Object[] row : postRepository.countByCategoryStatewide()) {
            byCategoryStatewide.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        Map<String, Long> byStatusStatewide = new LinkedHashMap<>();
        for (Object[] row : postRepository.countByStatusStatewide()) {
            byStatusStatewide.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        List<ConstituencySummary> topConstituencies = postRepository
                .topConstituenciesByPostCount(PageRequest.of(0, 10))
                .stream()
                .map(row -> ConstituencySummary.builder()
                        .id(((Number) row[0]).longValue())
                        .number(row[1] == null ? null : ((Number) row[1]).intValue())
                        .name(row[2] == null ? null : String.valueOf(row[2]))
                        .totalPosts(((Number) row[3]).longValue())
                        .resolvedCount(row[4] == null ? 0L : ((Number) row[4]).longValue())
                        .build())
                .toList();

        List<DayCount> byDay = toDayCounts(
                postRepository.countByDayStatewide(trendCutoff()));

        return StateStatsDto.builder()
                .totalConstituencies(totalConstituencies)
                .totalPosts(totalPosts)
                .totalResolved(totalResolved)
                .resolutionRatePct(resolutionRatePct)
                .byCategoryStatewide(byCategoryStatewide)
                .byStatusStatewide(byStatusStatewide)
                .topConstituencies(topConstituencies)
                .byDay(byDay)
                .build();
    }

    @SuppressWarnings("unused")
    private PostSummary toPostSummary(Post p) {
        return PostSummary.from(p);
    }
}
