package com.jobportal.dto.response;

import com.jobportal.model.enums.EmploymentType;
import java.time.LocalDateTime;

public record JobResponseDto(
        Long id,
        String title,
        String company,
        String location,
        EmploymentType employmentType,
        String salaryRange,
        String description,
        String requirements,
        boolean active,
        LocalDateTime createdAt) {
}
