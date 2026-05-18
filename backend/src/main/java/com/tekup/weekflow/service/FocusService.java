package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.FocusStatsResponse;
import com.tekup.weekflow.model.FocusSession;
import com.tekup.weekflow.model.FocusStatus;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.repository.FocusSessionRepository;
import com.tekup.weekflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FocusService {

    private final FocusSessionRepository focusSessionRepository;
    private final TaskRepository taskRepository;
    private final TaskService taskService;

    public FocusSession startFocus(String taskId, String userId) {
        Task task = taskService.getById(taskId, userId);
        focusSessionRepository.findByUserIdAndStatusIn(userId, List.of(FocusStatus.ACTIVE, FocusStatus.PAUSED))
                .ifPresent(s -> {
                    throw new IllegalStateException("Finish or stop your current focus session first");
                });
        Instant now = Instant.now();
        return focusSessionRepository.save(FocusSession.builder()
                .userId(userId)
                .taskId(task.getId())
                .status(FocusStatus.ACTIVE)
                .accumulatedSeconds(0)
                .lastTickAt(now)
                .startedAt(now)
                .build());
    }

    public FocusSession pauseFocus(String sessionId, String userId) {
        FocusSession session = getOwnedSession(sessionId, userId);
        if (session.getStatus() != FocusStatus.ACTIVE) {
            throw new IllegalStateException("Session is not active");
        }
        tick(session);
        session.setStatus(FocusStatus.PAUSED);
        session.setLastTickAt(null);
        return focusSessionRepository.save(session);
    }

    public FocusSession resumeFocus(String sessionId, String userId) {
        FocusSession session = getOwnedSession(sessionId, userId);
        if (session.getStatus() != FocusStatus.PAUSED) {
            throw new IllegalStateException("Session is not paused");
        }
        session.setStatus(FocusStatus.ACTIVE);
        session.setLastTickAt(Instant.now());
        return focusSessionRepository.save(session);
    }

    public FocusSession stopFocus(String sessionId, String userId) {
        FocusSession session = getOwnedSession(sessionId, userId);
        if (session.getStatus() == FocusStatus.COMPLETED) {
            return session;
        }
        if (session.getStatus() == FocusStatus.ACTIVE) {
            tick(session);
        }
        session.setStatus(FocusStatus.COMPLETED);
        session.setEndedAt(Instant.now());
        session.setLastTickAt(null);
        return focusSessionRepository.save(session);
    }

    public FocusStatsResponse getFocusStats(String taskId, String userId) {
        taskService.getById(taskId, userId);
        long total = focusSessionRepository.findByUserIdAndTaskId(userId, taskId).stream()
                .mapToLong(this::elapsedSeconds)
                .sum();
        var active = focusSessionRepository.findByUserIdAndTaskIdAndStatusIn(
                userId, taskId, List.of(FocusStatus.ACTIVE, FocusStatus.PAUSED));
        long sessionSeconds = 0;
        String activeId = null;
        String status = null;
        if (active.isPresent()) {
            FocusSession s = active.get();
            FocusSession copy = FocusSession.builder()
                    .id(s.getId())
                    .accumulatedSeconds(s.getAccumulatedSeconds())
                    .lastTickAt(s.getLastTickAt())
                    .status(s.getStatus())
                    .startedAt(s.getStartedAt())
                    .build();
            if (s.getStatus() == FocusStatus.ACTIVE) {
                tick(copy);
            }
            sessionSeconds = elapsedSeconds(copy);
            activeId = s.getId();
            status = s.getStatus().name();
        }
        return FocusStatsResponse.builder()
                .taskId(taskId)
                .totalSeconds(total)
                .sessionSeconds(sessionSeconds)
                .activeSessionId(activeId)
                .status(status)
                .build();
    }

    private FocusSession getOwnedSession(String sessionId, String userId) {
        FocusSession session = focusSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Focus session not found"));
        if (!session.getUserId().equals(userId)) {
            throw new IllegalStateException("Access denied");
        }
        return session;
    }

    private void tick(FocusSession session) {
        if (session.getLastTickAt() == null) return;
        long delta = Duration.between(session.getLastTickAt(), Instant.now()).getSeconds();
        if (delta > 0) {
            session.setAccumulatedSeconds(session.getAccumulatedSeconds() + delta);
        }
        session.setLastTickAt(Instant.now());
    }

    private long elapsedSeconds(FocusSession session) {
        long total = session.getAccumulatedSeconds();
        if (session.getStatus() == FocusStatus.ACTIVE && session.getLastTickAt() != null) {
            total += Duration.between(session.getLastTickAt(), Instant.now()).getSeconds();
        }
        return total;
    }
}
