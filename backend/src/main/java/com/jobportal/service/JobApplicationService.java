package com.jobportal.service;

import com.jobportal.dto.request.JobApplicationRequestDto;
import com.jobportal.dto.response.AdminStatsDto;
import com.jobportal.dto.response.JobApplicationResponseDto;
import com.jobportal.model.enums.ApplicationStatus;
import java.util.List;

public interface JobApplicationService {

    JobApplicationResponseDto submitApplication(Long applicantUserId, JobApplicationRequestDto request);

    List<JobApplicationResponseDto> getApplicationsForUser(Long applicantUserId);

    void withdrawApplication(Long applicationId, Long applicantUserId);

    List<JobApplicationResponseDto> getAllApplications(Long jobId, ApplicationStatus status);

    JobApplicationResponseDto updateStatus(Long applicationId, ApplicationStatus status);

    AdminStatsDto getAdminStats();
}
