package com.bcms.modules.audit.service;

import com.bcms.common.util.SecurityUtil;
import com.bcms.modules.audit.dto.AuditLogDto;
import com.bcms.modules.audit.entity.AuditLog;
import com.bcms.modules.audit.repository.AuditLogRepository;
import com.bcms.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repo;
    private final UserRepository userRepo;

    @Transactional
    public void log(String action, String entityType, String entityId, String details) {
        repo.save(AuditLog.builder()
                .actorUserId(SecurityUtil.currentUserIdOrSystem())
                .actionType(action).entityType(entityType).entityId(entityId)
                .details(details).actionOn(LocalDateTime.now()).build());
    }

    @Transactional(readOnly = true)
    public Page<AuditLogDto> search(String actor, String entityType, String entityId, String action, Pageable p) {
        return repo.search(actor, entityType, entityId, action, p).map(a -> {
            String name = userRepo.findById(a.getActorUserId()).map(u -> u.getFullName()).orElse(a.getActorUserId());
            return new AuditLogDto(a.getAuditId(), a.getActorUserId(), name, a.getActionType(),
                    a.getEntityType(), a.getEntityId(), a.getDetails(), a.getIpAddress(), a.getActionOn());
        });
    }
}
