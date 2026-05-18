package com.tekup.weekflow.service;

import com.tekup.weekflow.model.Role;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeamAccessService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public Team requireTeam(String teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new IllegalArgumentException("Team not found"));
    }

    public boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    public boolean isEngineerOfTeam(User user, Team team) {
        return user.getRole() == Role.ENGINEER
                && team.getEngineerSupervisorId() != null
                && team.getEngineerSupervisorId().equals(user.getId());
    }

    public boolean isMember(User user, Team team) {
        return team.getMemberIds() != null && team.getMemberIds().contains(user.getId());
    }

    public void assertTeamAccess(User user, String teamId) {
        if (isAdmin(user)) return;
        Team team = requireTeam(teamId);
        if (isMember(user, team) || isEngineerOfTeam(user, team)) return;
        throw new IllegalStateException("Access denied to team resources");
    }

    public void assertEngineerOrAdmin(User user) {
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.ENGINEER) return;
        throw new IllegalStateException("Engineer or admin access required");
    }
}
