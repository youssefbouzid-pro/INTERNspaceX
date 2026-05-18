package com.tekup.weekflow.dto;

import com.tekup.weekflow.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String userId;
    private String email;
    private String fullName;
    private Role role;
    private int score;
    private boolean teamLeader;
    private String teamId;
}
