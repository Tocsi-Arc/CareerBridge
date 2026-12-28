package com.jobportal.dto.request;

import com.jobportal.model.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusUpdateDto(
        @NotNull(message = "Application status is required")
        ApplicationStatus status) {
}
