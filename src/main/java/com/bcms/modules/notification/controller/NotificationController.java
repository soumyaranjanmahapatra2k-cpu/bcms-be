package com.bcms.modules.notification.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.dto.PageResponse;
import com.bcms.common.util.SecurityUtil;
import com.bcms.modules.notification.dto.NotificationDto;
import com.bcms.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    @GetMapping
    public ApiResponse<PageResponse<NotificationDto>> list(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.of(service.list(SecurityUtil.currentUserId(), PageRequest.of(page, size))));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unread() {
        return ApiResponse.ok(Map.of("count", service.unread(SecurityUtil.currentUserId())));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable String id) {
        service.markRead(id);
        return ApiResponse.ok("Marked read", null);
    }

    @PostMapping("/read-all")
    public ApiResponse<Map<String, Integer>> readAll() {
        return ApiResponse.ok("All read", Map.of("updated", service.markAllRead(SecurityUtil.currentUserId())));
    }
}
