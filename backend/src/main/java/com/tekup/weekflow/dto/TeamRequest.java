package com.tekup.weekflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class TeamRequest {
    @NotBlank
    private String name;
    private List<String> memberEmails;
}
