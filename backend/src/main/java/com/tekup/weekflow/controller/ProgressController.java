package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.ProgressStats;
import com.tekup.weekflow.service.ProgressService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @GetMapping
    public ResponseEntity<ProgressStats> stats() {
        return ResponseEntity.ok(progressService.getStats(SecurityUtils.currentUserId()));
    }
}
