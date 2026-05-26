package com.civictn.platform.engagement.repository;

import com.civictn.platform.engagement.entity.Upvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface UpvoteRepository extends JpaRepository<Upvote, Long> {

    boolean existsByPost_IdAndUser_Id(Long postId, Long userId);

    Optional<Upvote> findByPost_IdAndUser_Id(Long postId, Long userId);

    long countByPost_Id(Long postId);

    /** Bulk delete all upvotes by a user — used in GDPR account deletion. */
    @Modifying
    @Transactional
    @Query("delete from Upvote u where u.user.id = :uid")
    int deleteByUser_Id(@Param("uid") Long userId);
}
