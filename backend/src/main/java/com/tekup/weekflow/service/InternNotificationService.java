package com.tekup.weekflow.service;

import com.tekup.weekflow.model.Notification;
import com.tekup.weekflow.model.NotificationType;
import com.tekup.weekflow.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InternNotificationService {

    private final NotificationRepository notificationRepository;
    private final RealtimeService realtimeService;

    public Notification notify(String userId, NotificationType type, String title, String message) {
        Notification n = notificationRepository.save(Notification.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .message(message)
                .build());
        realtimeService.pushNotification(userId, n);
        return n;
    }

    public void notifyTeam(String teamId, NotificationType type, String title, String message,
                           java.util.function.Function<String, Boolean> memberFilter) {
        // callers pass member ids via team service
    }
}
