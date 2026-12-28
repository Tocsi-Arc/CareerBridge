package com.jobportal.dto.request;

import com.jobportal.model.enums.EmploymentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JobRequestDto(
        @NotBlank(message = "Job title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company must be at most 150 characters")
        String company,

        @NotBlank(message = "Location is required")
        @Size(max = 120, message = "Location must be at most 120 characters")
        String location,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @Size(max = 80, message = "Salary range must be at most 80 characters")
        String salaryRange,

        @NotBlank(message = "Job description is required")
        String description,

        String requirements,

        Boolean active) {
}
