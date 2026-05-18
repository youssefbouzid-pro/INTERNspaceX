package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.LeaderboardEntry;
import com.tekup.weekflow.model.Role;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    public List<LeaderboardEntry> leaderboard(String teamIdFilter) {
        List<User> students = userRepository.findByRoleOrderByScoreDesc(Role.STUDENT);
        Map<String, Team> teams = teamRepository.findAll().stream()
                .collect(Collectors.toMap(Team::getId, t -> t));
        List<LeaderboardEntry> entries = new ArrayList<>();
        int rank = 1;
        for (User u : students) {
            if (teamIdFilter != null && !teamIdFilter.equals(u.getTeamId())) continue;
            Team team = u.getTeamId() != null ? teams.get(u.getTeamId()) : null;
            entries.add(LeaderboardEntry.builder()
                    .rank(rank++)
                    .userId(u.getId())
                    .fullName(u.getFullName())
                    .score(u.getScore())
                    .teamId(u.getTeamId())
                    .teamName(team != null ? team.getName() : null)
                    .teamLeader(u.isTeamLeader())
                    .build());
        }
        return entries;
    }
}
