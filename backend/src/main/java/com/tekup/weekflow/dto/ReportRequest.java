package com.tekup.weekflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ReportRequest {
    @NotBlank
    private String title;
    private String content;
    @NotBlank
    private String teamId;
    private String taskId;
    private List<String> attachments;
}
