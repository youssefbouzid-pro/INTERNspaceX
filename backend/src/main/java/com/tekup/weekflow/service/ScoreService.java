package com.tekup.weekflow.service;

import com.tekup.weekflow.model.ScoreAction;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScoreService {

    private final UserRepository userRepository;

    public User addPoints(String userId, ScoreAction action) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        int points = switch (action) {
            case TASK_COMPLETED -> 10;
            case REPORT_UPLOADED -> 5;
            case FILE_UPLOADED -> 2;
            case TASK_APPROVED -> 5;
        };
        user.setScore(user.getScore() + points);
        return userRepository.save(user);
    }
}
