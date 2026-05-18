package com.tekup.weekflow.controller;

import com.tekup.weekflow.model.Notification;
import com.tekup.weekflow.service.NotificationService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<Notification>> list() {
        return ResponseEntity.ok(notificationService.getForUser(SecurityUtils.currentUserId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount() {
        return ResponseEntity.ok(Map.of(
                "count", notificationService.unreadCount(SecurityUtils.currentUserId())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Notification> markRead(@PathVariable String id) {
        return ResponseEntity.ok(notificationService.markRead(id, SecurityUtils.currentUserId()));
    }

    @PostMapping("/daily-reminder")
    public ResponseEntity<Void> dailyReminder() {
        notificationService.sendDailyReminder(SecurityUtils.currentUserId());
        return ResponseEntity.ok().build();
    }
}
