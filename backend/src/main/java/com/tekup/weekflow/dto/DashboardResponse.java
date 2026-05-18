package com.tekup.weekflow.dto;

import com.tekup.weekflow.model.Notification;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.TeamFile;
import com.tekup.weekflow.model.ChatMessage;
import com.tekup.weekflow.model.Workspace;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private int score;
    private boolean teamLeader;
    private Team team;
    private Workspace workspace;
    private Map<String, Long> taskStats;
    private List<Task> recentTasks;
    private List<TeamFile> recentFiles;
    private List<ChatMessage> recentMessages;
    private List<Notification> recentNotifications;
    private List<Map<String, Object>> weeklyActivity;
    private List<Map<String, Object>> scoreHistory;
}
