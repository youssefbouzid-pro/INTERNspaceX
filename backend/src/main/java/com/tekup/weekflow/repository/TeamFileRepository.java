package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.TeamFile;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TeamFileRepository extends MongoRepository<TeamFile, String> {
    List<TeamFile> findByTeamIdOrderByCreatedAtDesc(String teamId);
}
