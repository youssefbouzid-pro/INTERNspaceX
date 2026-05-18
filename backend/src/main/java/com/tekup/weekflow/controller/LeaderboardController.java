package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.LeaderboardEntry;
import com.tekup.weekflow.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping
    public ResponseEntity<List<LeaderboardEntry>> leaderboard(
            @RequestParam(required = false) String teamId) {
        return ResponseEntity.ok(leaderboardService.leaderboard(teamId));
    }
}
