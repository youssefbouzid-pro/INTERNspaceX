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
@Document(collection = "pomodoro_sessions")
public class PomodoroSession {

    @Id
    private String id;

    private String userId;

    private String taskId;

    private int workMinutes;

    private int breakMinutes;

    private boolean completed;

    @CreatedDate
    private Instant startedAt;

    private Instant endedAt;
}
