package com.jobportal.service.impl;

import com.jobportal.dto.request.JobApplicationRequestDto;
import com.jobportal.dto.response.AdminStatsDto;
import com.jobportal.dto.response.JobApplicationResponseDto;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ForbiddenException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.enums.ApplicationStatus;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.service.JobApplicationService;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobApplicationServiceImpl implements JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    public JobApplicationServiceImpl(
            JobApplicationRepository applicationRepository,
            JobRepository jobRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    @Override
    @Transactional
    public JobApplicationResponseDto submitApplication(Long applicantUserId, JobApplicationRequestDto request) {
        Job job = jobRepository.findById(request.jobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + request.jobId()));

        if (!job.isActive()) {
            throw new BadRequestException("This job posting is no longer accepting applications");
        }

        if (applicationRepository.existsByJobIdAndApplicantUserId(request.jobId(), applicantUserId)) {
            throw new DuplicateResourceException("You have already applied to this job");
        }

        JobApplication application = new JobApplication();
        application.setJobId(request.jobId());
        application.setApplicantUserId(applicantUserId);
        application.setApplicantName(request.applicantName().trim());
        application.setApplicantEmail(request.applicantEmail().trim().toLowerCase(Locale.ROOT));
        application.setPhone(trimToNull(request.phone()));
        application.setPortfolioUrl(trimToNull(request.portfolioUrl()));
        application.setCoverLetter(request.coverLetter().trim());
        application.setStatus(ApplicationStatus.APPLIED);

        JobApplication saved = applicationRepository.save(application);
        return toDto(saved);
    }

    @Override
    public List<JobApplicationResponseDto> getApplicationsForUser(Long applicantUserId) {
        return applicationRepository.findByApplicantUserId(applicantUserId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void withdrawApplication(Long applicationId, Long applicantUserId) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (!application.getApplicantUserId().equals(applicantUserId)) {
            throw new ForbiddenException("You can only withdraw your own applications");
        }

        applicationRepository.deleteById(applicationId);
    }

    @Override
    public List<JobApplicationResponseDto> getAllApplications(Long jobId, ApplicationStatus status) {
        return applicationRepository.findAllWithFilters(jobId, status)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public JobApplicationResponseDto updateStatus(Long applicationId, ApplicationStatus status) {
        int rows = applicationRepository.updateStatus(applicationId, status);
        if (rows == 0) {
            throw new ResourceNotFoundException("Application not found with id: " + applicationId);
        }
        JobApplication updated = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));
        return toDto(updated);
    }

    @Override
    public AdminStatsDto getAdminStats() {
        return new AdminStatsDto(
                jobRepository.countAll(),
                jobRepository.countActive(),
                applicationRepository.countAll(),
                applicationRepository.countByStatus());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private JobApplicationResponseDto toDto(JobApplication app) {
        return new JobApplicationResponseDto(
                app.getId(),
                app.getJobId(),
                app.getJobTitle(),
                app.getCompany(),
                app.getApplicantUserId(),
                app.getApplicantName(),
                app.getApplicantEmail(),
                app.getPhone(),
                app.getPortfolioUrl(),
                app.getCoverLetter(),
                app.getStatus(),
                app.getAppliedAt());
    }
}
