package com.civictn.platform.engagement.repository;

import com.civictn.platform.engagement.entity.Flag;
import com.civictn.platform.engagement.entity.FlagStatus;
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
public interface FlagRepository extends JpaRepository<Flag, Long> {

    Page<Flag> findByStatus(FlagStatus status, Pageable pageable);

    Optional<Flag> findFirstByPost_IdAndUser_IdAndStatus(Long postId, Long userId, FlagStatus status);

    /** Bulk delete all flags raised by a user — used in GDPR account deletion. */
    @Modifying
    @Transactional
    @Query("delete from Flag f where f.user.id = :uid")
    int deleteByUser_Id(@Param("uid") Long userId);
}
