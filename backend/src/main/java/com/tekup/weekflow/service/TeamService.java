package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.TeamRequest;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final WorkspaceService workspaceService;
    private final TeamMembershipSyncService teamMembershipSyncService;

    public Team create(String ownerId, TeamRequest request) {
        List<String> memberIds = new ArrayList<>();
        memberIds.add(ownerId);
        if (request.getMemberEmails() != null) {
            for (String email : request.getMemberEmails()) {
                userRepository.findByEmail(email).ifPresent(u -> {
                    if (!memberIds.contains(u.getId())) memberIds.add(u.getId());
                });
            }
        }
        Team team = teamRepository.save(Team.builder()
                .name(request.getName())
                .ownerId(ownerId)
                .teamLeaderId(ownerId)
                .memberIds(memberIds)
                .build());
        teamMembershipSyncService.syncAllMembers(team);
        workspaceService.createForTeam(teamRepository.findById(team.getId()).orElseThrow());
        userRepository.findById(ownerId).ifPresent(u -> {
            u.setTeamLeader(true);
            userRepository.save(u);
        });
        return teamRepository.findById(team.getId()).orElseThrow();
    }

    public List<Team> listForUser(String userId) {
        return teamRepository.findByMemberIdsContaining(userId);
    }

    public Team getById(String teamId, String userId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("Team not found"));
        if (!team.getMemberIds().contains(userId)) {
            throw new IllegalStateException("Access denied");
        }
        return team;
    }

    public List<User> members(String teamId, String userId) {
        Team team = getById(teamId, userId);
        return team.getMemberIds().stream()
                .map(id -> userRepository.findById(id).orElse(null))
                .filter(u -> u != null)
                .collect(Collectors.toList());
    }
}
