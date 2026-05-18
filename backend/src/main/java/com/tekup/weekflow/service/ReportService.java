package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.ReportRequest;
import com.tekup.weekflow.model.NotificationType;
import com.tekup.weekflow.model.Report;
import com.tekup.weekflow.model.ScoreAction;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final TeamAccessService teamAccessService;
    private final ScoreService scoreService;
    private final InternNotificationService internNotificationService;

    public List<Report> list(String teamId, User user) {
        teamAccessService.assertTeamAccess(user, teamId);
        return reportRepository.findByTeamIdOrderByCreatedAtDesc(teamId);
    }

    public Report create(ReportRequest request, User user) {
        teamAccessService.assertTeamAccess(user, request.getTeamId());
        Report report = reportRepository.save(Report.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .authorId(user.getId())
                .taskId(request.getTaskId())
                .teamId(request.getTeamId())
                .attachments(request.getAttachments() != null ? request.getAttachments() : List.of())
                .build());
        scoreService.addPoints(user.getId(), ScoreAction.REPORT_UPLOADED);
        Team team = teamAccessService.requireTeam(request.getTeamId());
        if (team.getEngineerSupervisorId() != null) {
            internNotificationService.notify(team.getEngineerSupervisorId(), NotificationType.REPORT_SUBMITTED,
                    "Report submitted", user.getFullName() + " submitted: " + report.getTitle());
        }
        return report;
    }
}
