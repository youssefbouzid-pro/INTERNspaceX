package com.tekup.weekflow.service;

import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.model.Workspace;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final TeamRepository teamRepository;
    private final TeamAccessService teamAccessService;

    public Workspace createForTeam(Team team) {
        if (team.getWorkspaceId() != null) {
            return workspaceRepository.findById(team.getWorkspaceId()).orElseThrow();
        }
        Workspace workspace = workspaceRepository.save(Workspace.builder()
                .teamId(team.getId())
                .name(team.getName() + " Workspace")
                .build());
        team.setWorkspaceId(workspace.getId());
        teamRepository.save(team);
        return workspace;
    }

    public Workspace getByTeamId(String teamId, User user) {
        teamAccessService.assertTeamAccess(user, teamId);
        return workspaceRepository.findByTeamId(teamId)
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found for team"));
    }

    public Workspace getForUserTeam(User user) {
        if (user.getTeamId() == null) {
            throw new IllegalStateException("User is not assigned to a team");
        }
        return getByTeamId(user.getTeamId(), user);
    }
}
