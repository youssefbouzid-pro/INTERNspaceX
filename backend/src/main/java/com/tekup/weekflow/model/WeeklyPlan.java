package com.tekup.weekflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "weekly_plans")
public class WeeklyPlan {

    @Id
    private String id;

    private String userId;

    private LocalDate weekStart;

    private LocalDate weekEnd;

    @Builder.Default
    private List<DayPlan> days = new ArrayList<>();

    private int totalScheduledMinutes;

    private int unscheduledMinutes;

    private Instant generatedAt;
}
