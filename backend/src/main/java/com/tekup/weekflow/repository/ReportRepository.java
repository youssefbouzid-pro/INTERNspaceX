package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.Report;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ReportRepository extends MongoRepository<Report, String> {
    List<Report> findByTeamIdOrderByCreatedAtDesc(String teamId);
}
