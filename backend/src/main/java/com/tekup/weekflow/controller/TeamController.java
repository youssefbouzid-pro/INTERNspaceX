package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.TeamRequest;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.service.TeamService;
import com.tekup.weekflow.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @GetMapping
    public ResponseEntity<List<Team>> list() {
        return ResponseEntity.ok(teamService.listForUser(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ResponseEntity<Team> create(@Valid @RequestBody TeamRequest request) {
        return ResponseEntity.ok(teamService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Team> get(@PathVariable String id) {
        return ResponseEntity.ok(teamService.getById(id, SecurityUtils.currentUserId()));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<User>> members(@PathVariable String id) {
        return ResponseEntity.ok(teamService.members(id, SecurityUtils.currentUserId()));
    }
}
