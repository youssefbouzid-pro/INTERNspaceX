package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.PomodoroSession;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface PomodoroSessionRepository extends MongoRepository<PomodoroSession, String> {
    List<PomodoroSession> findByUserIdAndStartedAtAfter(String userId, Instant after);
}
