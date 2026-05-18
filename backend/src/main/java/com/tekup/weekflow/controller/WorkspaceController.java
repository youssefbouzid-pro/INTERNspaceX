package com.tekup.weekflow.controller;

import com.tekup.weekflow.model.User;
import com.tekup.weekflow.model.Workspace;
import com.tekup.weekflow.service.WorkspaceService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @GetMapping("/me")
    public ResponseEntity<Workspace> myWorkspace() {
        User user = SecurityUtils.currentUser();
        return ResponseEntity.ok(workspaceService.getForUserTeam(user));
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<Workspace> byTeam(@PathVariable String teamId) {
        return ResponseEntity.ok(workspaceService.getByTeamId(teamId, SecurityUtils.currentUser()));
    }
}
