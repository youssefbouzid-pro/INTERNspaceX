package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.TaskRequest;
import com.tekup.weekflow.model.Priority;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.model.TaskCategory;
import com.tekup.weekflow.model.TaskStatus;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TaskRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TeamAccessService teamAccessService;

    public List<Task> findAllForUser(String userId) {
        return findVisibleTasks(userId);
    }

    public List<Task> findVisibleTasks(String userId) {
        User user = userRepository.findById(userId).orElseThrow();
        Map<String, Task> map = new LinkedHashMap<>();
        for (Task t : taskRepository.findByOwnerId(userId)) {
            map.put(t.getId(), t);
        }
        for (Task t : taskRepository.findByAssignedToId(userId)) {
            map.put(t.getId(), t);
        }
        if (user.getTeamId() != null) {
            for (Task t : taskRepository.findByTeamId(user.getTeamId())) {
                map.put(t.getId(), t);
            }
        }
        for (Task t : taskRepository.findBySharedWithUserIdsContaining(userId)) {
            map.put(t.getId(), t);
        }
        return new ArrayList<>(map.values());
    }

    public static boolean isTaskDone(Task task) {
        return task.isCompleted() || task.getStatus() == TaskStatus.DONE;
    }

    public Task getById(String taskId, String userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        assertAccess(task, userId);
        return task;
    }

    public Task create(String userId, TaskRequest request) {
        User user = userRepository.findById(userId).orElseThrow();
        String teamId = request.getTeamId() != null ? request.getTeamId() : user.getTeamId();
        Task task = Task.builder()
                .ownerId(userId)
                .assignedToId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .deadline(request.getDeadline())
                .dueDate(request.getDeadline())
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .estimatedMinutes(request.getEstimatedMinutes() > 0 ? request.getEstimatedMinutes() : 60)
                .category(request.getCategory() != null ? request.getCategory() : TaskCategory.OTHER)
                .teamId(teamId)
                .status(TaskStatus.TODO)
                .completed(false)
                .sharedWithUserIds(request.getSharedWithUserIds() != null
                        ? request.getSharedWithUserIds() : new ArrayList<>())
                .build();
        return taskRepository.save(task);
    }

    public Task update(String taskId, String userId, TaskRequest request) {
        Task task = getById(taskId, userId);
        if (!task.getOwnerId().equals(userId)) {
            throw new IllegalStateException("Only the owner can edit this task");
        }
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDeadline(request.getDeadline());
        task.setDueDate(request.getDeadline());
        task.setPriority(request.getPriority());
        task.setEstimatedMinutes(request.getEstimatedMinutes());
        task.setCategory(request.getCategory());
        if (request.getTeamId() != null) {
            task.setTeamId(request.getTeamId());
        }
        if (request.getSharedWithUserIds() != null) {
            task.setSharedWithUserIds(request.getSharedWithUserIds());
        }
        return taskRepository.save(task);
    }

    public void delete(String taskId, String userId) {
        Task task = getById(taskId, userId);
        if (!task.getOwnerId().equals(userId)) {
            throw new IllegalStateException("Only the owner can delete this task");
        }
        taskRepository.delete(task);
    }

    public Task toggleComplete(String taskId, String userId) {
        Task task = getById(taskId, userId);
        boolean done = !isTaskDone(task);
        task.setCompleted(done);
        task.setStatus(done ? TaskStatus.DONE : TaskStatus.TODO);
        return taskRepository.save(task);
    }

    private void assertAccess(Task task, String userId) {
        if (task.getOwnerId().equals(userId)) return;
        if (task.getAssignedToId() != null && task.getAssignedToId().equals(userId)) return;
        if (task.getSharedWithUserIds() != null && task.getSharedWithUserIds().contains(userId)) return;
        if (task.getTeamId() != null) {
            try {
                teamAccessService.assertTeamAccess(
                        userRepository.findById(userId).orElseThrow(), task.getTeamId());
                return;
            } catch (IllegalStateException ignored) {
            }
        }
        throw new IllegalStateException("Access denied");
    }
}
