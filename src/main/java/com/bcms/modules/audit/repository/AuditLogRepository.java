package com.bcms.modules.audit.repository;

import com.bcms.modules.audit.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
    @Query("select a from AuditLog a where (:actor is null or a.actorUserId = :actor) " +
           "and (:entityType is null or a.entityType = :entityType) " +
           "and (:entityId is null or a.entityId = :entityId) " +
           "and (:action is null or a.actionType = :action) " +
           "order by a.actionOn desc")
    Page<AuditLog> search(@Param("actor") String actor,
                          @Param("entityType") String entityType,
                          @Param("entityId") String entityId,
                          @Param("action") String action,
                          Pageable pageable);
}
