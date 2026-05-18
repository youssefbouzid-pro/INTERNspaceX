package com.tekup.weekflow.service;

import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamMembershipSyncService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    public void ensureMemberOnTeam(Team team, String userId) {
        if (userId == null || userId.isBlank()) return;
        if (!team.getMemberIds().contains(userId)) {
            team.getMemberIds().add(userId);
            teamRepository.save(team);
        }
        userRepository.findById(userId).ifPresent(u -> linkUserToTeam(u, team.getId()));
    }

    public void syncAllMembers(Team team) {
        List<String> memberIds = new ArrayList<>(team.getMemberIds());
        if (team.getTeamLeaderId() != null && !memberIds.contains(team.getTeamLeaderId())) {
            memberIds.add(team.getTeamLeaderId());
        }
        if (team.getEngineerSupervisorId() != null && !memberIds.contains(team.getEngineerSupervisorId())) {
            memberIds.add(team.getEngineerSupervisorId());
        }
        team.setMemberIds(memberIds);
        teamRepository.save(team);
        for (String memberId : memberIds) {
            userRepository.findById(memberId).ifPresent(u -> linkUserToTeam(u, team.getId()));
        }
    }

    public void linkUserToTeam(User user, String teamId) {
        if (user.getTeamId() != null && !user.getTeamId().equals(teamId)) {
            throw new IllegalStateException("User " + user.getEmail() + " already belongs to another team");
        }
        user.setTeamId(teamId);
        if (!user.getTeamIds().contains(teamId)) {
            user.getTeamIds().add(teamId);
        }
        userRepository.save(user);
    }
}
