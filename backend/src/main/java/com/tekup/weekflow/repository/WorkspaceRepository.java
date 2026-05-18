package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.Workspace;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface WorkspaceRepository extends MongoRepository<Workspace, String> {
    Optional<Workspace> findByTeamId(String teamId);
}
