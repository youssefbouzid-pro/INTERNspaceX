package com.tekup.weekflow.service;

import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.TaskRepository;
import com.tekup.weekflow.repository.TeamRepository;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TeamRepository teamRepository;

    public List<User> allUsers() {
        return userRepository.findAll();
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userRepository.count());
        stats.put("taskCount", taskRepository.count());
        stats.put("teamCount", teamRepository.count());
        return stats;
    }
}
