package com.jobportal.service;

import com.jobportal.dto.request.JobRequestDto;
import com.jobportal.dto.response.JobResponseDto;
import com.jobportal.model.enums.EmploymentType;
import java.util.List;

public interface JobService {

    List<JobResponseDto> getJobs(String keyword, String location, EmploymentType type, boolean activeOnly);

    JobResponseDto getJobById(Long id, boolean activeOnly);

    JobResponseDto createJob(JobRequestDto request);

    JobResponseDto updateJob(Long id, JobRequestDto request);

    void deleteJob(Long id);
}
