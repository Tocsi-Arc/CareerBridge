package com.jobportal.service.impl;

import com.jobportal.dto.request.JobRequestDto;
import com.jobportal.dto.response.JobResponseDto;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.model.Job;
import com.jobportal.model.enums.EmploymentType;
import com.jobportal.repository.JobRepository;
import com.jobportal.service.JobService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;

    public JobServiceImpl(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public List<JobResponseDto> getJobs(String keyword, String location, EmploymentType type, boolean activeOnly) {
        return jobRepository.findJobs(keyword, location, type, activeOnly)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public JobResponseDto getJobById(Long id, boolean activeOnly) {
        Job job = jobRepository.findById(id)
                .filter(j -> !activeOnly || j.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        return toDto(job);
    }

    @Override
    @Transactional
    public JobResponseDto createJob(JobRequestDto request) {
        Job job = new Job();
        applyRequest(job, request, request.active() == null || request.active());
        Job saved = jobRepository.save(job);
        return toDto(saved);
    }

    @Override
    @Transactional
    public JobResponseDto updateJob(Long id, JobRequestDto request) {
        Job existing = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));

        boolean activeFlag = request.active() != null ? request.active() : existing.isActive();
        applyRequest(existing, request, activeFlag);
        jobRepository.update(existing);
        return toDto(existing);
    }

    @Override
    @Transactional
    public void deleteJob(Long id) {
        int rows = jobRepository.deleteById(id);
        if (rows == 0) {
            throw new ResourceNotFoundException("Job not found with id: " + id);
        }
    }

    private void applyRequest(Job job, JobRequestDto request, boolean active) {
        job.setTitle(request.title().trim());
        job.setCompany(request.company().trim());
        job.setLocation(request.location().trim());
        job.setEmploymentType(request.employmentType());
        job.setSalaryRange(trimToNull(request.salaryRange()));
        job.setDescription(request.description().trim());
        job.setRequirements(trimToNull(request.requirements()));
        job.setActive(active);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private JobResponseDto toDto(Job job) {
        return new JobResponseDto(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getSalaryRange(),
                job.getDescription(),
                job.getRequirements(),
                job.isActive(),
                job.getCreatedAt());
    }
}
