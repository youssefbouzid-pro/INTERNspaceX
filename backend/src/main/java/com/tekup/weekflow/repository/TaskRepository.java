package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByOwnerId(String ownerId);
    List<Task> findByOwnerIdAndCompletedFalse(String ownerId);
    List<Task> findByOwnerIdAndDeadlineBetween(String ownerId, LocalDate start, LocalDate end);
    List<Task> findBySharedWithUserIdsContaining(String userId);
    List<Task> findByTeamId(String teamId);
    List<Task> findByAssignedToId(String assignedToId);
    List<Task> findByTeamIdAndStatus(String teamId, com.tekup.weekflow.model.TaskStatus status);
}
