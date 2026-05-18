package com.tekup.weekflow.service;

import com.tekup.weekflow.model.FileType;
import com.tekup.weekflow.model.NotificationType;
import com.tekup.weekflow.model.ScoreAction;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.TeamFile;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TeamFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamFileService {

    private final TeamFileRepository teamFileRepository;
    private final TeamAccessService teamAccessService;
    private final ScoreService scoreService;
    private final InternNotificationService internNotificationService;

    @Value("${weekflow.upload.dir:./uploads}")
    private String uploadDir;

    public List<TeamFile> list(String teamId, User user) {
        teamAccessService.assertTeamAccess(user, teamId);
        return teamFileRepository.findByTeamIdOrderByCreatedAtDesc(teamId);
    }

    public TeamFile upload(String teamId, MultipartFile file, FileType type, User user) throws IOException {
        teamAccessService.assertTeamAccess(user, teamId);
        Path dir = Paths.get(uploadDir, teamId);
        Files.createDirectories(dir);
        String storedName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path target = dir.resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        TeamFile teamFile = teamFileRepository.save(TeamFile.builder()
                .fileName(file.getOriginalFilename())
                .filePath(target.toString())
                .uploadedById(user.getId())
                .teamId(teamId)
                .type(type != null ? type : FileType.PROJECT)
                .build());
        scoreService.addPoints(user.getId(), ScoreAction.FILE_UPLOADED);
        Team team = teamAccessService.requireTeam(teamId);
        for (String memberId : team.getMemberIds()) {
            if (!memberId.equals(user.getId())) {
                internNotificationService.notify(memberId, NotificationType.FILE_UPLOADED,
                        "New file uploaded", user.getFullName() + " uploaded " + teamFile.getFileName());
            }
        }
        return teamFile;
    }

    public TeamFile requireFile(String fileId, User user) {
        TeamFile teamFile = teamFileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("File not found"));
        teamAccessService.assertTeamAccess(user, teamFile.getTeamId());
        return teamFile;
    }

    public Resource download(String fileId, User user) throws IOException {
        TeamFile teamFile = requireFile(fileId, user);
        Path path = Paths.get(teamFile.getFilePath());
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists()) throw new IllegalArgumentException("File missing on disk");
        return resource;
    }

    public void delete(String fileId, User user) {
        TeamFile teamFile = teamFileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("File not found"));
        teamAccessService.assertTeamAccess(user, teamFile.getTeamId());
        try {
            Files.deleteIfExists(Paths.get(teamFile.getFilePath()));
        } catch (IOException ignored) {}
        teamFileRepository.delete(teamFile);
    }
}
