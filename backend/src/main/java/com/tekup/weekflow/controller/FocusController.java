package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.FocusStatsResponse;
import com.tekup.weekflow.model.FocusSession;
import com.tekup.weekflow.service.FocusService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/focus")
@RequiredArgsConstructor
public class FocusController {

    private final FocusService focusService;

    @PostMapping("/start/{taskId}")
    public ResponseEntity<FocusSession> start(@PathVariable String taskId) {
        return ResponseEntity.ok(focusService.startFocus(taskId, SecurityUtils.currentUserId()));
    }

    @PostMapping("/{sessionId}/pause")
    public ResponseEntity<FocusSession> pause(@PathVariable String sessionId) {
        return ResponseEntity.ok(focusService.pauseFocus(sessionId, SecurityUtils.currentUserId()));
    }

    @PostMapping("/{sessionId}/resume")
    public ResponseEntity<FocusSession> resume(@PathVariable String sessionId) {
        return ResponseEntity.ok(focusService.resumeFocus(sessionId, SecurityUtils.currentUserId()));
    }

    @PostMapping("/{sessionId}/stop")
    public ResponseEntity<FocusSession> stop(@PathVariable String sessionId) {
        return ResponseEntity.ok(focusService.stopFocus(sessionId, SecurityUtils.currentUserId()));
    }

    @GetMapping("/stats/{taskId}")
    public ResponseEntity<FocusStatsResponse> stats(@PathVariable String taskId) {
        return ResponseEntity.ok(focusService.getFocusStats(taskId, SecurityUtils.currentUserId()));
    }
}
