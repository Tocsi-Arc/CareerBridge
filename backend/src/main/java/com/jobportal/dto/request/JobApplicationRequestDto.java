package com.jobportal.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JobApplicationRequestDto(
        @NotNull(message = "Job ID is required")
        Long jobId,

        @NotBlank(message = "Applicant name is required")
        @Size(max = 120, message = "Name must be at most 120 characters")
        String applicantName,

        @NotBlank(message = "Applicant email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 160, message = "Email must be at most 160 characters")
        String applicantEmail,

        @Size(max = 40, message = "Phone number must be at most 40 characters")
        String phone,

        @Size(max = 255, message = "Portfolio URL must be at most 255 characters")
        String portfolioUrl,

        @NotBlank(message = "Cover letter is required")
        @Size(min = 20, max = 4000, message = "Cover letter must be between 20 and 4000 characters")
        String coverLetter) {
}
