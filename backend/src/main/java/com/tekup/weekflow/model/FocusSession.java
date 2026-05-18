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
@Document(collection = "focus_sessions")
public class FocusSession {

    @Id
    private String id;

    private String userId;

    private String taskId;

    @Builder.Default
    private FocusStatus status = FocusStatus.ACTIVE;

    @Builder.Default
    private long accumulatedSeconds = 0;

    private Instant lastTickAt;

    @CreatedDate
    private Instant startedAt;

    private Instant endedAt;
}
