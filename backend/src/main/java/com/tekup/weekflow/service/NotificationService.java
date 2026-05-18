package com.tekup.weekflow.service;

import com.tekup.weekflow.model.Notification;
import com.tekup.weekflow.model.NotificationType;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.repository.NotificationRepository;
import com.tekup.weekflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TaskRepository taskRepository;
    private final RealtimeService realtimeService;

    public List<Notification> getForUser(String userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long unreadCount(String userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    public Notification markRead(String notificationId, String userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!n.getUserId().equals(userId)) {
            throw new IllegalStateException("Access denied");
        }
        n.setRead(true);
        n = notificationRepository.save(n);
        realtimeService.pushNotification(userId, n);
        return n;
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void scanDeadlinesAndOverdue() {
        List<Task> openTasks = taskRepository.findAll().stream()
                .filter(t -> !t.isCompleted() && t.getDeadline() != null)
                .toList();

        LocalDate today = LocalDate.now();
        for (Task task : openTasks) {
            if (task.getDeadline().isBefore(today)) {
                createIfNew(task.getOwnerId(), NotificationType.OVERDUE,
                        "Overdue: " + task.getTitle(),
                        "Task \"" + task.getTitle() + "\" was due on " + task.getDeadline(),
                        task.getId());
            } else if (!task.getDeadline().isAfter(today.plusDays(2))) {
                createIfNew(task.getOwnerId(), NotificationType.DEADLINE_APPROACHING,
                        "Deadline soon: " + task.getTitle(),
                        "Due on " + task.getDeadline(),
                        task.getId());
            }
        }
    }

    public void sendDailyReminder(String userId) {
        notificationRepository.save(Notification.builder()
                .userId(userId)
                .type(NotificationType.DAILY_REMINDER)
                .title("Daily planning reminder")
                .message("Review your weekly plan and tackle today's scheduled blocks.")
                .build());
    }

    private void createIfNew(String userId, NotificationType type, String title, String message, String taskId) {
        boolean exists = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .anyMatch(n -> taskId.equals(n.getRelatedTaskId()) && type == n.getType() && !n.isRead());
        if (!exists) {
            notificationRepository.save(Notification.builder()
                    .userId(userId)
                    .type(type)
                    .title(title)
                    .message(message)
                    .relatedTaskId(taskId)
                    .build());
        }
    }
}
