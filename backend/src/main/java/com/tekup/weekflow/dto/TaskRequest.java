package com.tekup.weekflow.dto;

import com.tekup.weekflow.model.Priority;
import com.tekup.weekflow.model.TaskCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class TaskRequest {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private LocalDate deadline;
    @NotNull
    private Priority priority;
    @Positive
    private int estimatedMinutes;
    private TaskCategory category;
    private String teamId;
    private List<String> sharedWithUserIds;
}
