package com.civictn.platform.engagement.repository;

import com.civictn.platform.engagement.entity.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    boolean existsByPost_IdAndUser_Id(Long postId, Long userId);

    Optional<Bookmark> findByPost_IdAndUser_Id(Long postId, Long userId);

    Page<Bookmark> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    long countByPost_Id(Long postId);

    /** Bulk delete all bookmarks for a user — used in GDPR account deletion. */
    @Modifying
    @Transactional
    @Query("delete from Bookmark b where b.user.id = :uid")
    int deleteByUser_Id(@Param("uid") Long userId);
}
