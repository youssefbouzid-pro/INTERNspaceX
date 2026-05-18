package com.tekup.weekflow.dto;

import com.tekup.weekflow.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TeamTaskRequest {
    @NotBlank
    private String title;
    private String description;
    @NotBlank
    private String teamId;
    private String assignedToId;
    private LocalDate dueDate;
    private TaskStatus status;
}
