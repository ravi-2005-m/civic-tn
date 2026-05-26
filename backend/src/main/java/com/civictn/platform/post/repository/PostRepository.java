package com.civictn.platform.post.repository;

import com.civictn.platform.post.entity.Post;
import com.civictn.platform.post.entity.PostCategory;
import com.civictn.platform.post.entity.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {

    Page<Post> findByConstituency_Id(Long id, Pageable pageable);

    long countByConstituency_Id(Long id);

    long countByConstituency_IdAndStatus(Long id, PostStatus status);

    long countByConstituency_IdAndCategory(Long id, PostCategory category);

    /** Paginated list of posts authored by a specific user — used by /users/me/posts. */
    Page<Post> findByUser_Id(Long userId, Pageable pageable);

    /** Bulk delete all posts by a user — used in GDPR account deletion. Relies on
     *  Post.images having cascade=ALL, orphanRemoval=true at the entity level. */
    @Modifying
    @Transactional
    @Query("delete from Post p where p.user.id = :uid")
    int deleteByUser_Id(@Param("uid") Long userId);

    /** Top N posts in a constituency, ordered by upvote count descending — used by analytics. */
    List<Post> findTop5ByConstituency_IdOrderByUpvoteCountDesc(Long constituencyId);

    /**
     * Group-by category for a single constituency. Each row: [PostCategory category, Long count].
     * Used by AnalyticsService#getConstituencyStats.
     */
    @Query("select p.category, count(p) from Post p where p.constituency.id = :cid group by p.category")
    List<Object[]> countByCategoryForConstituency(@Param("cid") Long constituencyId);

    /**
     * Group-by type for a single constituency. Each row: [PostType type, Long count].
     */
    @Query("select p.type, count(p) from Post p where p.constituency.id = :cid group by p.type")
    List<Object[]> countByTypeForConstituency(@Param("cid") Long constituencyId);

    /**
     * Group-by status statewide. Each row: [PostStatus status, Long count]. Used by state stats.
     */
    @Query("select p.status, count(p) from Post p group by p.status")
    List<Object[]> countByStatusStatewide();

    /**
     * Group-by category statewide. Each row: [PostCategory category, Long count]. Used by state stats.
     */
    @Query("select p.category, count(p) from Post p group by p.category")
    List<Object[]> countByCategoryStatewide();

    /**
     * Top constituencies by total post count, with resolved subcount.
     * Each row: [Long constituencyId, Integer number, String name, Long totalPosts, Long resolvedCount].
     */
    @Query("""
            select c.id, c.number, c.name, count(p),
                   sum(case when p.status = com.civictn.platform.post.entity.PostStatus.RESOLVED then 1 else 0 end)
            from Post p join p.constituency c
            group by c.id, c.number, c.name
            order by count(p) desc
            """)
    List<Object[]> topConstituenciesByPostCount(Pageable pageable);

    /** Total posts resolved statewide — used for resolution-rate computation. */
    long countByStatus(PostStatus status);

    /**
     * Statewide daily post counts since {@code since}. Each row: [java.sql.Date day, Long count].
     * Used by the "posts over time" line chart on the dashboard.
     */
    @Query(value = """
            select DATE(p.created_at) as day, count(*) as cnt
            from posts p
            where p.created_at >= :since
            group by DATE(p.created_at)
            order by day asc
            """, nativeQuery = true)
    List<Object[]> countByDayStatewide(@Param("since") Instant since);

    /**
     * Daily post counts since {@code since} for a single constituency.
     * Each row: [java.sql.Date day, Long count].
     */
    @Query(value = """
            select DATE(p.created_at) as day, count(*) as cnt
            from posts p
            where p.constituency_id = :cid and p.created_at >= :since
            group by DATE(p.created_at)
            order by day asc
            """, nativeQuery = true)
    List<Object[]> countByDayForConstituency(@Param("cid") Long constituencyId,
                                             @Param("since") Instant since);
}
