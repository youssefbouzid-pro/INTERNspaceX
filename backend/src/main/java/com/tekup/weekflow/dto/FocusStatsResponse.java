package com.tekup.weekflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FocusStatsResponse {
    private String taskId;
    private long totalSeconds;
    private long sessionSeconds;
    private String activeSessionId;
    private String status;
}
