package com.tekup.weekflow.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tasks")
public class Task {

    @Id
    private String id;

    private String ownerId;

    private String title;

    private String description;

    private LocalDate deadline;

    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    @Builder.Default
    private int estimatedMinutes = 60;

    @Builder.Default
    private TaskCategory category = TaskCategory.OTHER;

    @Builder.Default
    private boolean completed = false;

    @Builder.Default
    private TaskStatus status = TaskStatus.TODO;

    private String assignedToId;

    private String teamId;

    private LocalDate dueDate;

    @Builder.Default
    private boolean approved = false;

    @Builder.Default
    private List<String> sharedWithUserIds = new ArrayList<>();

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
