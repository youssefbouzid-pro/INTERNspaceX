package com.tekup.weekflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgressStats {
    private int totalTasks;
    private int completedTasks;
    private double completionPercentage;
    private int totalEstimatedMinutes;
    private int completedMinutes;
    private int pomodoroSessionsThisWeek;
    private int weeklyScheduledMinutes;
    private int weeklyCapacityMinutes;
}
