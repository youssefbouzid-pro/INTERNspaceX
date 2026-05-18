package com.tekup.weekflow.controller;

import com.tekup.weekflow.model.FileType;
import com.tekup.weekflow.model.TeamFile;
import com.tekup.weekflow.service.TeamFileService;
import com.tekup.weekflow.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/teams/{teamId}/files")
@RequiredArgsConstructor
public class TeamFileController {

    private final TeamFileService teamFileService;

    @GetMapping
    public ResponseEntity<List<TeamFile>> list(@PathVariable String teamId) {
        return ResponseEntity.ok(teamFileService.list(teamId, SecurityUtils.currentUser()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TeamFile> upload(
            @PathVariable String teamId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "PROJECT") FileType type) throws IOException {
        return ResponseEntity.ok(teamFileService.upload(teamId, file, type, SecurityUtils.currentUser()));
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> download(@PathVariable String teamId, @PathVariable String fileId) throws IOException {
        TeamFile meta = teamFileService.requireFile(fileId, SecurityUtils.currentUser());
        if (!meta.getTeamId().equals(teamId)) {
            throw new IllegalArgumentException("File does not belong to this team");
        }
        Resource resource = teamFileService.download(fileId, SecurityUtils.currentUser());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + meta.getFileName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> delete(@PathVariable String teamId, @PathVariable String fileId) {
        teamFileService.delete(fileId, SecurityUtils.currentUser());
        return ResponseEntity.noContent().build();
    }
}
