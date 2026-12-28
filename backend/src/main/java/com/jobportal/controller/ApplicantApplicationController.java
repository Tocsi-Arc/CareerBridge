package com.jobportal.controller;

import com.jobportal.config.SessionConstants;
import com.jobportal.dto.request.JobApplicationRequestDto;
import com.jobportal.dto.response.JobApplicationResponseDto;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.service.JobApplicationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class ApplicantApplicationController {

    private final JobApplicationService applicationService;

    public ApplicantApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponseDto> submitApplication(
            @Valid @RequestBody JobApplicationRequestDto request,
            HttpSession session) {
        Long userId = extractUserId(session);
        JobApplicationResponseDto created = applicationService.submitApplication(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/my")
    public ResponseEntity<List<JobApplicationResponseDto>> getMyApplications(HttpSession session) {
        Long userId = extractUserId(session);
        return ResponseEntity.ok(applicationService.getApplicationsForUser(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> withdrawApplication(@PathVariable Long id, HttpSession session) {
        Long userId = extractUserId(session);
        applicationService.withdrawApplication(id, userId);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(HttpSession session) {
        Object userIdAttr = session != null ? session.getAttribute(SessionConstants.USER_ID) : null;
        if (!(userIdAttr instanceof Long userId)) {
            throw new UnauthorizedException("Please log in to continue");
        }
        return userId;
    }
}
