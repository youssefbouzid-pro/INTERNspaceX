package com.tekup.weekflow.service;

import com.tekup.weekflow.config.SchedulerProperties;
import com.tekup.weekflow.dto.ScheduleSuggestion;
import com.tekup.weekflow.model.*;
import com.tekup.weekflow.repository.TaskRepository;
import com.tekup.weekflow.repository.WeeklyPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WeeklySchedulerService {

    private final TaskRepository taskRepository;
    private final WeeklyPlanRepository weeklyPlanRepository;
    private final SchedulerProperties schedulerProperties;

    public WeeklyPlan generatePlan(String userId, LocalDate weekStart) {
        LocalDate monday = weekStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        List<Task> tasks = collectSchedulableTasks(userId, monday, sunday);
        List<Task> sorted = sortTasksForScheduling(tasks);

        int maxMinutesPerDay = schedulerProperties.getMaxHoursPerDay() * 60;
        List<DayPlan> dayPlans = initWeekDays(monday);
        int unscheduled = 0;

        for (Task task : sorted) {
            int remaining = task.getEstimatedMinutes();
            LocalDate targetDay = resolveTargetDay(task.getDeadline(), monday, sunday);

            while (remaining > 0) {
                DayPlan slot = findBestDay(dayPlans, targetDay, maxMinutesPerDay);
                if (slot == null) {
                    unscheduled += remaining;
                    break;
                }
                int available = maxMinutesPerDay - slot.getTotalMinutes();
                int chunk = Math.min(remaining, available);
                if (chunk <= 0) {
                    targetDay = targetDay.minusDays(1);
                    if (targetDay.isBefore(monday)) {
                        unscheduled += remaining;
                        break;
                    }
                    continue;
                }
                slot.getBlocks().add(ScheduledBlock.builder()
                        .taskId(task.getId())
                        .taskTitle(task.getTitle())
                        .priority(task.getPriority())
                        .durationMinutes(chunk)
                        .category(task.getCategory())
                        .build());
                slot.setTotalMinutes(slot.getTotalMinutes() + chunk);
                slot.setOverloaded(slot.getTotalMinutes() > maxMinutesPerDay);
                remaining -= chunk;
            }
        }

        int totalScheduled = dayPlans.stream().mapToInt(DayPlan::getTotalMinutes).sum();

        WeeklyPlan plan = WeeklyPlan.builder()
                .userId(userId)
                .weekStart(monday)
                .weekEnd(sunday)
                .days(dayPlans)
                .totalScheduledMinutes(totalScheduled)
                .unscheduledMinutes(unscheduled)
                .generatedAt(Instant.now())
                .build();

        weeklyPlanRepository.findByUserIdAndWeekStart(userId, monday)
                .ifPresent(existing -> plan.setId(existing.getId()));

        return weeklyPlanRepository.save(plan);
    }

    public Optional<WeeklyPlan> getPlan(String userId, LocalDate weekStart) {
        LocalDate monday = weekStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return weeklyPlanRepository.findByUserIdAndWeekStart(userId, monday);
    }

    public ScheduleSuggestion analyzePlan(WeeklyPlan plan) {
        int maxMinutes = schedulerProperties.getMaxHoursPerDay() * 60;
        int weeklyCapacity = schedulerProperties.getDefaultWeeklyCapacityHours() * 60;

        List<String> overloaded = plan.getDays().stream()
                .filter(d -> d.getTotalMinutes() > maxMinutes)
                .map(DayPlan::getDayName)
                .collect(Collectors.toList());

        List<String> recommendations = new ArrayList<>();
        if (!overloaded.isEmpty()) {
            recommendations.add("Move some tasks from " + String.join(", ", overloaded)
                    + " to days with lighter load.");
        }
        if (plan.getUnscheduledMinutes() > 0) {
            recommendations.add("You have " + (plan.getUnscheduledMinutes() / 60)
                    + "h of work that could not fit this week. Consider extending deadlines or reducing estimates.");
        }

        int lightest = plan.getDays().stream()
                .mapToInt(DayPlan::getTotalMinutes)
                .min().orElse(0);
        if (lightest < maxMinutes / 2) {
            recommendations.add("Some days are under-utilized — redistribute tasks for better balance.");
        }

        int free = Math.max(0, weeklyCapacity - plan.getTotalScheduledMinutes());

        return ScheduleSuggestion.builder()
                .overloadedDays(overloaded)
                .recommendations(recommendations)
                .estimatedFreeMinutes(free)
                .build();
    }

    private List<Task> collectSchedulableTasks(String userId, LocalDate start, LocalDate end) {
        List<Task> owned = taskRepository.findByOwnerIdAndCompletedFalse(userId);
        List<Task> shared = taskRepository.findBySharedWithUserIdsContaining(userId);
        Set<String> seen = new HashSet<>();
        List<Task> all = new ArrayList<>();
        for (Task t : owned) {
            if (seen.add(t.getId())) all.add(t);
        }
        for (Task t : shared) {
            if (seen.add(t.getId()) && !t.isCompleted()) all.add(t);
        }
        return all.stream()
                .filter(t -> t.getDeadline() == null || !t.getDeadline().isBefore(start.minusDays(7)))
                .collect(Collectors.toList());
    }

    private List<Task> sortTasksForScheduling(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator
                        .comparing(Task::getPriority, (a, b) -> Integer.compare(b.getWeight(), a.getWeight()))
                        .thenComparing(t -> t.getDeadline() != null ? t.getDeadline() : LocalDate.MAX))
                .collect(Collectors.toList());
    }

    private List<DayPlan> initWeekDays(LocalDate monday) {
        List<DayPlan> days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            days.add(DayPlan.builder()
                    .date(date)
                    .dayName(date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                    .blocks(new ArrayList<>())
                    .totalMinutes(0)
                    .overloaded(false)
                    .build());
        }
        return days;
    }

    private LocalDate resolveTargetDay(LocalDate deadline, LocalDate monday, LocalDate sunday) {
        if (deadline == null) return sunday;
        if (deadline.isBefore(monday)) return monday;
        if (deadline.isAfter(sunday)) return sunday;
        return deadline;
    }

    private DayPlan findBestDay(List<DayPlan> days, LocalDate preferred, int maxMinutes) {
        int idx = (int) java.time.temporal.ChronoUnit.DAYS.between(days.get(0).getDate(), preferred);
        idx = Math.max(0, Math.min(6, idx));

        for (int offset = 0; offset < 7; offset++) {
            int forward = idx - offset;
            if (forward >= 0 && days.get(forward).getTotalMinutes() < maxMinutes) {
                return days.get(forward);
            }
            int backward = idx + offset;
            if (backward < 7 && days.get(backward).getTotalMinutes() < maxMinutes) {
                return days.get(backward);
            }
        }
        return null;
    }
}
