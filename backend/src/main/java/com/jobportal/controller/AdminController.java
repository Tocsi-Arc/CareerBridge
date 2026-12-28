package com.jobportal.controller;

import com.jobportal.dto.request.ApplicationStatusUpdateDto;
import com.jobportal.dto.request.JobRequestDto;
import com.jobportal.dto.response.AdminStatsDto;
import com.jobportal.dto.response.JobApplicationResponseDto;
import com.jobportal.dto.response.JobResponseDto;
import com.jobportal.model.enums.ApplicationStatus;
import com.jobportal.service.JobApplicationService;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JobService jobService;
    private final JobApplicationService applicationService;

    public AdminController(JobService jobService, JobApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDto> getStats() {
        return ResponseEntity.ok(applicationService.getAdminStats());
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponseDto>> listAllJobs() {
        return ResponseEntity.ok(jobService.getJobs(null, null, null, false));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<JobResponseDto> getJobForEdit(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id, false));
    }

    @PostMapping("/jobs")
    public ResponseEntity<JobResponseDto> createJob(@Valid @RequestBody JobRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request));
    }

    @PutMapping("/jobs/{id}")
    public ResponseEntity<JobResponseDto> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequestDto request) {
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/applications")
    public ResponseEntity<List<JobApplicationResponseDto>> listApplications(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) ApplicationStatus status) {
        return ResponseEntity.ok(applicationService.getAllApplications(jobId, status));
    }

    @PatchMapping("/applications/{id}/status")
    public ResponseEntity<JobApplicationResponseDto> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateDto request) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request.status()));
    }
}
