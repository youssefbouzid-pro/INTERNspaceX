package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.ScheduleSuggestion;
import com.tekup.weekflow.model.WeeklyPlan;
import com.tekup.weekflow.service.PdfExportService;
import com.tekup.weekflow.service.WeeklySchedulerService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final WeeklySchedulerService schedulerService;
    private final PdfExportService pdfExportService;

    @PostMapping("/generate")
    public ResponseEntity<WeeklyPlan> generate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        LocalDate start = weekStart != null ? weekStart : LocalDate.now();
        return ResponseEntity.ok(schedulerService.generatePlan(SecurityUtils.currentUserId(), start));
    }

    @GetMapping
    public ResponseEntity<WeeklyPlan> getPlan(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        LocalDate start = weekStart != null ? weekStart : LocalDate.now();
        return schedulerService.getPlan(SecurityUtils.currentUserId(), start)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(
                        schedulerService.generatePlan(SecurityUtils.currentUserId(), start)));
    }

    @GetMapping("/suggestions")
    public ResponseEntity<ScheduleSuggestion> suggestions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        LocalDate start = weekStart != null ? weekStart : LocalDate.now();
        WeeklyPlan plan = schedulerService.getPlan(SecurityUtils.currentUserId(), start)
                .orElseGet(() -> schedulerService.generatePlan(SecurityUtils.currentUserId(), start));
        return ResponseEntity.ok(schedulerService.analyzePlan(plan));
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) throws Exception {
        LocalDate start = weekStart != null ? weekStart : LocalDate.now();
        byte[] pdf = pdfExportService.exportWeeklyReport(SecurityUtils.currentUserId(), start);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=weekflow-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
