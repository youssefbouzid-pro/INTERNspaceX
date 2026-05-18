package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.TeamTaskRequest;
import com.tekup.weekflow.model.NotificationType;
import com.tekup.weekflow.model.ScoreAction;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.model.TaskStatus;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamTaskService {

    private final TaskRepository taskRepository;
    private final TeamAccessService teamAccessService;
    private final ScoreService scoreService;
    private final InternNotificationService internNotificationService;

    public List<Task> listByTeam(String teamId, User user) {
        teamAccessService.assertTeamAccess(user, teamId);
        return taskRepository.findByTeamId(teamId);
    }

    public Task assign(TeamTaskRequest request, User engineer) {
        teamAccessService.assertEngineerOrAdmin(engineer);
        teamAccessService.assertTeamAccess(engineer, request.getTeamId());
        Task task = taskRepository.save(Task.builder()
                .ownerId(engineer.getId())
                .title(request.getTitle())
                .description(request.getDescription())
                .teamId(request.getTeamId())
                .assignedToId(request.getAssignedToId())
                .dueDate(request.getDueDate())
                .deadline(request.getDueDate())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .build());
        if (request.getAssignedToId() != null) {
            internNotificationService.notify(request.getAssignedToId(), NotificationType.TASK_ASSIGNED,
                    "New task assigned", "Task: " + task.getTitle());
        }
        return task;
    }

    public Task updateStatus(String taskId, TaskStatus status, User user) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found"));
        teamAccessService.assertTeamAccess(user, task.getTeamId());
        boolean canUpdate = user.getId().equals(task.getAssignedToId())
                || user.getId().equals(task.getOwnerId())
                || teamAccessService.isEngineerOfTeam(user, teamAccessService.requireTeam(task.getTeamId()))
                || teamAccessService.isAdmin(user);
        if (!canUpdate) throw new IllegalStateException("Access denied");
        task.setStatus(status);
        task.setCompleted(status == TaskStatus.DONE);
        task = taskRepository.save(task);
        if (status == TaskStatus.DONE && task.getAssignedToId() != null) {
            scoreService.addPoints(task.getAssignedToId(), ScoreAction.TASK_COMPLETED);
            internNotificationService.notify(task.getOwnerId(), NotificationType.TASK_COMPLETED,
                    "Task completed", task.getTitle() + " marked as done");
        }
        return task;
    }

    public Task approve(String taskId, User engineer) {
        teamAccessService.assertEngineerOrAdmin(engineer);
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("Task not found"));
        if (task.getStatus() != TaskStatus.DONE) {
            throw new IllegalStateException("Task must be DONE before approval");
        }
        if (task.isApproved()) return task;
        task.setApproved(true);
        task = taskRepository.save(task);
        if (task.getAssignedToId() != null) {
            scoreService.addPoints(task.getAssignedToId(), ScoreAction.TASK_APPROVED);
        }
        return task;
    }
}
