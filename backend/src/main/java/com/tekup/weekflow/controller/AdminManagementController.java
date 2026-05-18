package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.AdminTeamRequest;
import com.tekup.weekflow.dto.AdminUserRequest;
import com.tekup.weekflow.model.Role;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.service.AdminManagementService;
import com.tekup.weekflow.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminManagementController {

    private final AdminManagementService adminManagementService;
    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> users(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminManagementService.listUsers(search, role));
    }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.ok(adminManagementService.createUser(request));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id, @Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.ok(adminManagementService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        adminManagementService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{userId}/team/{teamId}")
    public ResponseEntity<Void> assignTeam(
            @PathVariable String userId,
            @PathVariable String teamId,
            @RequestParam(defaultValue = "false") boolean leader) {
        adminManagementService.assignUserToTeam(userId, teamId, leader);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/teams")
    public ResponseEntity<List<Team>> teams() {
        return ResponseEntity.ok(adminManagementService.listTeams());
    }

    @PostMapping("/teams")
    public ResponseEntity<Team> createTeam(@Valid @RequestBody AdminTeamRequest request) {
        return ResponseEntity.ok(adminManagementService.createTeam(request));
    }

    @PutMapping("/teams/{id}")
    public ResponseEntity<Team> updateTeam(@PathVariable String id, @Valid @RequestBody AdminTeamRequest request) {
        return ResponseEntity.ok(adminManagementService.updateTeam(id, request));
    }

    @DeleteMapping("/teams/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable String id) {
        adminManagementService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/teams/{teamId}/leader/{userId}")
    public ResponseEntity<Void> setLeader(@PathVariable String teamId, @PathVariable String userId) {
        adminManagementService.setTeamLeader(teamId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/teams/{teamId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable String teamId, @PathVariable String userId) {
        adminManagementService.removeMemberFromTeam(teamId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(adminService.dashboard());
    }
}
