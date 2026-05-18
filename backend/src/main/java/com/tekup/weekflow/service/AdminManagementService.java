package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.AdminTeamRequest;
import com.tekup.weekflow.dto.AdminUserRequest;
import com.tekup.weekflow.model.Role;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminManagementService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final InternNotificationService internNotificationService;
    private final WorkspaceService workspaceService;
    private final TeamMembershipSyncService teamMembershipSyncService;

    public List<User> listUsers(String search, Role role) {
        return userRepository.findAll().stream()
                .filter(u -> search == null || search.isBlank()
                        || (u.getFullName() != null && u.getFullName().toLowerCase().contains(search.toLowerCase()))
                        || (u.getEmail() != null && u.getEmail().toLowerCase().contains(search.toLowerCase())))
                .filter(u -> role == null || u.getRole() == role)
                .collect(Collectors.toList());
    }

    public User createUser(AdminUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Role role = request.getRole() != null ? request.getRole() : Role.STUDENT;
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Cannot create admin via this endpoint");
        }
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(
                        request.getPassword() != null ? request.getPassword() : "ChangeMe123!"))
                .fullName(request.getFullName())
                .role(role)
                .build();
        user = userRepository.save(user);
        if (request.getTeamId() != null) {
            assignUserToTeam(user.getId(), request.getTeamId(), false);
            user = userRepository.findById(user.getId()).orElseThrow();
        }
        return user;
    }

    public User updateUser(String id, AdminUserRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRole() != null && request.getRole() != Role.ADMIN) {
            user.setRole(request.getRole());
        }
        user = userRepository.save(user);
        if (request.getTeamId() != null) {
            assignUserToTeam(id, request.getTeamId(), user.isTeamLeader());
        }
        return userRepository.findById(id).orElseThrow();
    }

    public void deleteUser(String id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalStateException("Cannot delete admin");
        }
        if (user.getTeamId() != null) {
            removeMemberFromTeam(user.getTeamId(), id);
        }
        userRepository.delete(user);
    }

    public List<Team> listTeams() {
        return teamRepository.findAll();
    }

    @Transactional
    public Team createTeam(AdminTeamRequest request) {
        List<String> members = request.getMemberIds() != null
                ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>();
        if (request.getTeamLeaderId() != null && !members.contains(request.getTeamLeaderId())) {
            members.add(request.getTeamLeaderId());
        }
        if (request.getEngineerSupervisorId() != null && !members.contains(request.getEngineerSupervisorId())) {
            members.add(request.getEngineerSupervisorId());
        }
        Team team = teamRepository.save(Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .teamLeaderId(request.getTeamLeaderId())
                .engineerSupervisorId(request.getEngineerSupervisorId())
                .ownerId(request.getTeamLeaderId())
                .memberIds(members)
                .build());

        teamMembershipSyncService.syncAllMembers(team);
        workspaceService.createForTeam(teamRepository.findById(team.getId()).orElseThrow());

        if (request.getTeamLeaderId() != null) {
            setTeamLeader(team.getId(), request.getTeamLeaderId());
        }
        return teamRepository.findById(team.getId()).orElseThrow();
    }

    @Transactional
    public Team updateTeam(String id, AdminTeamRequest request) {
        Team team = teamRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Team not found"));
        if (request.getName() != null) team.setName(request.getName());
        if (request.getDescription() != null) team.setDescription(request.getDescription());
        if (request.getEngineerSupervisorId() != null) {
            team.setEngineerSupervisorId(request.getEngineerSupervisorId());
            teamMembershipSyncService.ensureMemberOnTeam(team, request.getEngineerSupervisorId());
        }
        if (request.getMemberIds() != null) {
            for (String memberId : new ArrayList<>(team.getMemberIds())) {
                if (!request.getMemberIds().contains(memberId)) {
                    removeMemberFromTeam(id, memberId);
                }
            }
            team = teamRepository.findById(id).orElseThrow();
            team.setMemberIds(new ArrayList<>(request.getMemberIds()));
            teamRepository.save(team);
        }
        team = teamRepository.save(team);
        teamMembershipSyncService.syncAllMembers(team);
        if (team.getWorkspaceId() == null) {
            workspaceService.createForTeam(team);
        }
        if (request.getTeamLeaderId() != null) {
            setTeamLeader(id, request.getTeamLeaderId());
        }
        return teamRepository.findById(id).orElseThrow();
    }

    public void deleteTeam(String id) {
        Team team = teamRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Team not found"));
        for (String memberId : new ArrayList<>(team.getMemberIds())) {
            userRepository.findById(memberId).ifPresent(u -> {
                u.setTeamId(null);
                u.setTeamLeader(false);
                u.getTeamIds().remove(id);
                userRepository.save(u);
            });
        }
        teamRepository.delete(team);
    }

    public void assignUserToTeam(String userId, String teamId, boolean asLeader) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new IllegalArgumentException("Team not found"));
        teamMembershipSyncService.ensureMemberOnTeam(team, userId);
        teamMembershipSyncService.linkUserToTeam(user, teamId);
        if (team.getWorkspaceId() == null) {
            workspaceService.createForTeam(teamRepository.findById(teamId).orElseThrow());
        }
        if (asLeader) setTeamLeader(teamId, userId);
    }

    public void removeMemberFromTeam(String teamId, String userId) {
        Team team = teamRepository.findById(teamId).orElseThrow();
        team.getMemberIds().remove(userId);
        if (userId.equals(team.getTeamLeaderId())) {
            team.setTeamLeaderId(null);
        }
        teamRepository.save(team);
        userRepository.findById(userId).ifPresent(u -> {
            u.setTeamId(null);
            u.setTeamLeader(false);
            u.getTeamIds().remove(teamId);
            userRepository.save(u);
        });
    }

    public void setTeamLeader(String teamId, String userId) {
        Team team = teamRepository.findById(teamId).orElseThrow();
        userRepository.findByTeamIdAndTeamLeaderTrue(teamId).ifPresent(prev -> {
            prev.setTeamLeader(false);
            userRepository.save(prev);
        });
        teamMembershipSyncService.ensureMemberOnTeam(team, userId);
        User leader = userRepository.findById(userId).orElseThrow();
        leader.setTeamLeader(true);
        teamMembershipSyncService.linkUserToTeam(leader, teamId);
        team.setTeamLeaderId(userId);
        teamRepository.save(team);
        internNotificationService.notify(userId, com.tekup.weekflow.model.NotificationType.TEAM_LEADER_ASSIGNED,
                "Team Leader", "You have been assigned as team leader for " + team.getName());
    }
}
