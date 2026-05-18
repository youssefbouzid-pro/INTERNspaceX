package com.tekup.weekflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleSuggestion {
    private List<String> overloadedDays;
    private List<String> recommendations;
    @Builder.Default
    private int estimatedFreeMinutes = 0;
}
