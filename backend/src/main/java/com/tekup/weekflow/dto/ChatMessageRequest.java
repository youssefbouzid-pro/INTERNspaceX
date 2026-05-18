package com.tekup.weekflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageRequest {
    @NotBlank
    private String teamId;
    @NotBlank
    private String content;
    private String fileName;
}
