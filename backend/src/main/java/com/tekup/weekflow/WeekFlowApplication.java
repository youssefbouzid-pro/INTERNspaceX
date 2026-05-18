package com.tekup.weekflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WeekFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeekFlowApplication.class, args);
    }
}
