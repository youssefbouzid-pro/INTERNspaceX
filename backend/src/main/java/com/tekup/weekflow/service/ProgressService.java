package com.tekup.weekflow.service;

import com.tekup.weekflow.config.SchedulerProperties;
import com.tekup.weekflow.dto.ProgressStats;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.model.WeeklyPlan;
import com.tekup.weekflow.repository.PomodoroSessionRepository;
import com.tekup.weekflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final TaskRepository taskRepository;
    private final WeeklySchedulerService schedulerService;
    private final PomodoroSessionRepository pomodoroSessionRepository;
    private final SchedulerProperties schedulerProperties;

    public ProgressStats getStats(String userId) {
        List<Task> tasks = taskRepository.findByOwnerId(userId);
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(Task::isCompleted).count();
        int totalEst = tasks.stream().mapToInt(Task::getEstimatedMinutes).sum();
        int completedEst = tasks.stream().filter(Task::isCompleted).mapToInt(Task::getEstimatedMinutes).sum();

        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Instant weekStart = monday.atStartOfDay().toInstant(java.time.ZoneOffset.UTC);

        long pomodoros = pomodoroSessionRepository.findByUserIdAndStartedAtAfter(userId, weekStart).stream()
                .filter(PomodoroSession -> PomodoroSession.isCompleted())
                .count();

        int scheduled = schedulerService.getPlan(userId, LocalDate.now())
                .map(WeeklyPlan::getTotalScheduledMinutes)
                .orElse(0);

        return ProgressStats.builder()
                .totalTasks(total)
                .completedTasks(completed)
                .completionPercentage(total == 0 ? 0 : (completed * 100.0) / total)
                .totalEstimatedMinutes(totalEst)
                .completedMinutes(completedEst)
                .pomodoroSessionsThisWeek((int) pomodoros)
                .weeklyScheduledMinutes(scheduled)
                .weeklyCapacityMinutes(schedulerProperties.getDefaultWeeklyCapacityHours() * 60)
                .build();
    }
}
