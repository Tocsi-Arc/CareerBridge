package com.jobportal.dto.response;

import java.util.Map;

public record AdminStatsDto(
        long totalJobs,
        long activeJobs,
        long totalApplications,
        Map<String, Long> statusCounts) {
}
