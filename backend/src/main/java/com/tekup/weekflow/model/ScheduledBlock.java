package com.tekup.weekflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledBlock {

    private String taskId;
    private String taskTitle;
    private Priority priority;
    private int durationMinutes;
    private TaskCategory category;
}
