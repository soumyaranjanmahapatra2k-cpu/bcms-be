package com.bcms.modules.notification.service;

import com.bcms.modules.notification.dto.NotificationDto;
import com.bcms.modules.notification.entity.Notification;
import com.bcms.modules.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repo;
    private final SimpMessagingTemplate ws;
    private final JavaMailSender mailSender;

    @Value("${bcms.mail.enabled:false}") private boolean mailEnabled;
    @Value("${bcms.mail.from:noreply@bcms.local}") private String mailFrom;

    @Transactional
    public void send(String userId, String type, String title, String message, String caseId, String linkUrl) {
        Notification n = repo.save(Notification.builder()
                .recipientUserId(userId).type(type).title(title).message(message)
                .caseId(caseId).linkUrl(linkUrl).read(false).build());
        push(userId, toDto(n));
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        if (!mailEnabled) {
            log.info("[Email DISABLED] to={} subject={}", to, subject);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception ex) {
            log.warn("Email send failed to {}: {}", to, ex.getMessage());
        }
    }

    private void push(String userId, NotificationDto dto) {
        try {
            ws.convertAndSendToUser(userId, "/queue/notifications", dto);
            ws.convertAndSend("/topic/notifications/" + userId, dto);
        } catch (Exception ex) {
            log.debug("WS push failed: {}", ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> list(String userId, Pageable pageable) {
        return repo.findByRecipientUserIdOrderByCreatedOnDesc(userId, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public long unread(String userId) { return repo.countByRecipientUserIdAndReadFalse(userId); }

    @Transactional
    public void markRead(String id) {
        repo.findById(id).ifPresent(n -> n.setRead(true));
    }

    @Transactional
    public int markAllRead(String userId) { return repo.markAllRead(userId); }

    private NotificationDto toDto(Notification n) {
        return new NotificationDto(n.getNotificationId(), n.getType(), n.getTitle(), n.getMessage(),
                n.getCaseId(), n.isRead(), n.getLinkUrl(), n.getCreatedOn());
    }
}
