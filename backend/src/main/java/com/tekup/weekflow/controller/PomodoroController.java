package com.tekup.weekflow.controller;

import com.tekup.weekflow.model.PomodoroSession;
import com.tekup.weekflow.service.PomodoroService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pomodoro")
@RequiredArgsConstructor
public class PomodoroController {

    private final PomodoroService pomodoroService;

    @PostMapping("/start")
    public ResponseEntity<PomodoroSession> start(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(pomodoroService.start(
                SecurityUtils.currentUserId(), body.get("taskId")));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<PomodoroSession> complete(@PathVariable String id) {
        return ResponseEntity.ok(pomodoroService.complete(id, SecurityUtils.currentUserId()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<PomodoroSession>> history() {
        return ResponseEntity.ok(pomodoroService.history(SecurityUtils.currentUserId()));
    }
}
