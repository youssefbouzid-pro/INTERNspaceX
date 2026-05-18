package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.ReportRequest;
import com.tekup.weekflow.model.Report;
import com.tekup.weekflow.service.ReportService;
import com.tekup.weekflow.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<List<Report>> list(@RequestParam String teamId) {
        return ResponseEntity.ok(reportService.list(teamId, SecurityUtils.currentUser()));
    }

    @PostMapping
    public ResponseEntity<Report> create(@Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.create(request, SecurityUtils.currentUser()));
    }
}
