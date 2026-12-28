package com.jobportal.controller;

import com.jobportal.dto.response.JobResponseDto;
import com.jobportal.model.enums.EmploymentType;
import com.jobportal.service.JobService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<List<JobResponseDto>> listActiveJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) EmploymentType type) {
        return ResponseEntity.ok(jobService.getJobs(keyword, location, type, true));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponseDto> getActiveJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id, true));
    }
}
