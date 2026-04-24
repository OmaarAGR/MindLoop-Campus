package com.mindloop.campus.dto;

import com.mindloop.campus.enums.AlertStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAlertStatusRequest(
        @NotNull AlertStatus status
) {
}
