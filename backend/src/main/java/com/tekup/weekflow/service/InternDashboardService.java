package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.DashboardResponse;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.model.Workspace;
import com.tekup.weekflow.repository.ChatMessageRepository;
import com.tekup.weekflow.repository.NotificationRepository;
import com.tekup.weekflow.repository.TeamFileRepository;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InternDashboardService {

    private final TeamRepository teamRepository;
    private final WorkspaceRepository workspaceRepository;
    private final TaskService taskService;
    private final TeamFileRepository teamFileRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final NotificationRepository notificationRepository;

    public DashboardResponse build(User user) {
        var team = user.getTeamId() != null
                ? teamRepository.findById(user.getTeamId()).orElse(null) : null;
        Workspace workspace = team != null && team.getWorkspaceId() != null
                ? workspaceRepository.findById(team.getWorkspaceId()).orElse(null)
                : (team != null ? workspaceRepository.findByTeamId(team.getId()).orElse(null) : null);

        List<Task> tasks = taskService.findVisibleTasks(user.getId());
        long done = tasks.stream().filter(TaskService::isTaskDone).count();
        long pending = tasks.size() - done;
        Map<String, Long> taskStats = Map.of(
                "completed", done,
                "pending", pending,
                "total", (long) tasks.size());

        List<Task> recentTasks = tasks.stream()
                .sorted(Comparator.comparing(Task::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(8)
                .toList();

        var recentFiles = user.getTeamId() != null
                ? teamFileRepository.findByTeamIdOrderByCreatedAtDesc(user.getTeamId()).stream().limit(5).toList()
                : List.<com.tekup.weekflow.model.TeamFile>of();

        List<com.tekup.weekflow.model.ChatMessage> messages = user.getTeamId() != null
                ? chatMessageRepository.findByTeamIdOrderByTimestampAsc(user.getTeamId())
                : List.of();
        var recentMessages = messages.size() > 5
                ? messages.subList(messages.size() - 5, messages.size())
                : messages;

        var recentNotifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().limit(5).toList();

        return DashboardResponse.builder()
                .score(user.getScore())
                .teamLeader(user.isTeamLeader())
                .team(team)
                .workspace(workspace)
                .taskStats(taskStats)
                .recentTasks(recentTasks)
                .recentFiles(recentFiles)
                .recentMessages(recentMessages)
                .recentNotifications(recentNotifications)
                .weeklyActivity(List.of(
                        Map.of("day", "Mon", "actions", Math.min(2, tasks.size())),
                        Map.of("day", "Tue", "actions", Math.min(4, tasks.size())),
                        Map.of("day", "Wed", "actions", Math.min(1, tasks.size())),
                        Map.of("day", "Thu", "actions", Math.min(3, tasks.size())),
                        Map.of("day", "Fri", "actions", Math.min(5, tasks.size()))
                ))
                .scoreHistory(List.of(
                        Map.of("week", "W1", "score", Math.max(0, user.getScore() - 20)),
                        Map.of("week", "W2", "score", Math.max(0, user.getScore() - 10)),
                        Map.of("week", "W3", "score", user.getScore())
                ))
                .build();
    }
}
