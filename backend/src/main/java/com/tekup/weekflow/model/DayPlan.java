package com.tekup.weekflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DayPlan {

    private LocalDate date;
    private String dayName;

    @Builder.Default
    private List<ScheduledBlock> blocks = new ArrayList<>();

    @Builder.Default
    private int totalMinutes = 0;

    @Builder.Default
    private boolean overloaded = false;
}
