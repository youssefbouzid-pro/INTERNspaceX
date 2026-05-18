package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.Role;
import com.tekup.weekflow.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRoleOrderByScoreDesc(Role role);
    List<User> findByTeamId(String teamId);
    Optional<User> findByTeamIdAndTeamLeaderTrue(String teamId);
}
