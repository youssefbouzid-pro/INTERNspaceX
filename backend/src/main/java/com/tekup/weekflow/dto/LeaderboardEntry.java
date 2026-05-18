package com.tekup.weekflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntry {
    private int rank;
    private String userId;
    private String fullName;
    private int score;
    private String teamId;
    private String teamName;
    private boolean teamLeader;
}
