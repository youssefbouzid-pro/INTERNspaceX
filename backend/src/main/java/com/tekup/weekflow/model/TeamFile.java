package com.tekup.weekflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "team_files")
public class TeamFile {

    @Id
    private String id;

    private String fileName;

    private String filePath;

    private String uploadedById;

    private String teamId;

    @Builder.Default
    private FileType type = FileType.PROJECT;

    @CreatedDate
    private Instant createdAt;
}
