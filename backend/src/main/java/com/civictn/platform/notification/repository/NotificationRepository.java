package com.civictn.platform.notification.repository;

import com.civictn.platform.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    long countByUserIdAndReadFalse(Long userId);

    @Modifying
    @Transactional
    @Query("update Notification n set n.read = true where n.userId = :uid")
    int markAllRead(@Param("uid") Long userId);

    /** Bulk delete all notifications for a user — used in GDPR account deletion. */
    @Modifying
    @Transactional
    @Query("delete from Notification n where n.userId = :uid")
    int deleteByUserId(@Param("uid") Long userId);
}
