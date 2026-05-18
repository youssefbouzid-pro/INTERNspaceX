package com.tekup.weekflow.config;

import com.tekup.weekflow.security.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, SchedulerProperties.class})
public class WeekFlowPropertiesConfig {
}
