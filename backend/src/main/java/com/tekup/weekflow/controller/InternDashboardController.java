package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.DashboardResponse;
import com.tekup.weekflow.service.InternDashboardService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/intern-dashboard")
@RequiredArgsConstructor
public class InternDashboardController {

    private final InternDashboardService internDashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(internDashboardService.build(SecurityUtils.currentUser()));
    }
}
