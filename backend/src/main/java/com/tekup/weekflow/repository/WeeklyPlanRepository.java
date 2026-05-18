package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.WeeklyPlan;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface WeeklyPlanRepository extends MongoRepository<WeeklyPlan, String> {
    Optional<WeeklyPlan> findByUserIdAndWeekStart(String userId, LocalDate weekStart);
}
