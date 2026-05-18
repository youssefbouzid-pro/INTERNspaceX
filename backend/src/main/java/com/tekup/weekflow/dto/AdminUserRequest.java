package com.tekup.weekflow.dto;

import com.tekup.weekflow.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminUserRequest {
    @NotBlank
    private String fullName;
    @Email
    @NotBlank
    private String email;
    private String password;
    private Role role;
    private String teamId;
}
