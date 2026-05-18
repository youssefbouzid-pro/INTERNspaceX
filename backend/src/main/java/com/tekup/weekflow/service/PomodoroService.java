package com.tekup.weekflow.service;

import com.tekup.weekflow.model.PomodoroSession;
import com.tekup.weekflow.repository.PomodoroSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PomodoroService {

    private static final int DEFAULT_WORK = 25;
    private static final int DEFAULT_BREAK = 5;

    private final PomodoroSessionRepository repository;

    public PomodoroSession start(String userId, String taskId) {
        return repository.save(PomodoroSession.builder()
                .userId(userId)
                .taskId(taskId)
                .workMinutes(DEFAULT_WORK)
                .breakMinutes(DEFAULT_BREAK)
                .completed(false)
                .startedAt(Instant.now())
                .build());
    }

    public PomodoroSession complete(String sessionId, String userId) {
        PomodoroSession session = repository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        if (!session.getUserId().equals(userId)) {
            throw new IllegalStateException("Access denied");
        }
        session.setCompleted(true);
        session.setEndedAt(Instant.now());
        return repository.save(session);
    }

    public List<PomodoroSession> history(String userId) {
        return repository.findByUserIdAndStartedAtAfter(
                userId, Instant.now().minusSeconds(30L * 24 * 3600));
    }
}
