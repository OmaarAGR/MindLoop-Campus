package com.mindloop.campus.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateDailyCheckRequest(
        @NotNull @Min(1) @Max(5) Integer moodScore,
        @NotNull @Min(1) @Max(5) Integer stressLevel,
        @NotNull @Min(1) @Max(5) Integer sleepQuality,
        @NotNull @Min(1) @Max(5) Integer energyLevel,
        @NotNull @Min(1) @Max(5) Integer isolationLevel,
        @NotNull @Min(1) @Max(5) Integer academicPressure,
        @Size(max = 1000) String freeText
) {
}
