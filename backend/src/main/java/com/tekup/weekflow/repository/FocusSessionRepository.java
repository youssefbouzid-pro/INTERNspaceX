package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.FocusSession;
import com.tekup.weekflow.model.FocusStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FocusSessionRepository extends MongoRepository<FocusSession, String> {
    Optional<FocusSession> findByUserIdAndTaskIdAndStatusIn(String userId, String taskId, List<FocusStatus> statuses);
    Optional<FocusSession> findByUserIdAndStatusIn(String userId, List<FocusStatus> statuses);
    List<FocusSession> findByTaskId(String taskId);
    List<FocusSession> findByUserIdAndTaskId(String userId, String taskId);
}
