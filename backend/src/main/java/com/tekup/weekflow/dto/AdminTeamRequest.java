package com.tekup.weekflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AdminTeamRequest {
    @NotBlank
    private String name;
    private String description;
    private String teamLeaderId;
    private String engineerSupervisorId;
    private List<String> memberIds;
}
