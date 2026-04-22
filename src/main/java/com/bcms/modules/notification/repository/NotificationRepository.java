package com.bcms.modules.notification.repository;

import com.bcms.modules.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    Page<Notification> findByRecipientUserIdOrderByCreatedOnDesc(String userId, Pageable pageable);
    long countByRecipientUserIdAndReadFalse(String userId);

    @Modifying
    @Query("update Notification n set n.read = true where n.recipientUserId = :uid and n.read = false")
    int markAllRead(@Param("uid") String userId);
}
