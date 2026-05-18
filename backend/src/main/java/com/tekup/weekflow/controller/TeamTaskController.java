package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.TeamTaskRequest;
import com.tekup.weekflow.model.Task;
import com.tekup.weekflow.model.TaskStatus;
import com.tekup.weekflow.service.TeamTaskService;
import com.tekup.weekflow.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/team-tasks")
@RequiredArgsConstructor
public class TeamTaskController {

    private final TeamTaskService teamTaskService;

    @GetMapping
    public ResponseEntity<List<Task>> list(@RequestParam String teamId) {
        return ResponseEntity.ok(teamTaskService.listByTeam(teamId, SecurityUtils.currentUser()));
    }

    @PostMapping
    public ResponseEntity<Task> assign(@Valid @RequestBody TeamTaskRequest request) {
        return ResponseEntity.ok(teamTaskService.assign(request, SecurityUtils.currentUser()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(@PathVariable String id, @RequestParam TaskStatus status) {
        return ResponseEntity.ok(teamTaskService.updateStatus(id, status, SecurityUtils.currentUser()));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Task> approve(@PathVariable String id) {
        return ResponseEntity.ok(teamTaskService.approve(id, SecurityUtils.currentUser()));
    }
}
