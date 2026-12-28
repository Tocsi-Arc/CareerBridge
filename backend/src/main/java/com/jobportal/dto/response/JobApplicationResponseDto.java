package com.jobportal.dto.response;

import com.jobportal.model.enums.ApplicationStatus;
import java.time.LocalDateTime;

public record JobApplicationResponseDto(
        Long id,
        Long jobId,
        String jobTitle,
        String company,
        Long applicantUserId,
        String applicantName,
        String applicantEmail,
        String phone,
        String portfolioUrl,
        String coverLetter,
        ApplicationStatus status,
        LocalDateTime appliedAt) {
}
