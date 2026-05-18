package com.tekup.weekflow.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "weekflow.scheduler")
public class SchedulerProperties {
    private int maxHoursPerDay = 8;
    private int defaultWeeklyCapacityHours = 40;
}
