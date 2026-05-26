package com.civictn.platform.engagement.repository;

import com.civictn.platform.engagement.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByPost_IdOrderByCreatedAtAsc(Long postId, Pageable pageable);

    long countByPost_Id(Long postId);

    /** Bulk delete all comments by a user — used in GDPR account deletion. */
    @Modifying
    @Transactional
    @Query("delete from Comment c where c.user.id = :uid")
    int deleteByUser_Id(@Param("uid") Long userId);
}
