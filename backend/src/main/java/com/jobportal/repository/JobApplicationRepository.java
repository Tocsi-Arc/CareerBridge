package com.jobportal.repository;

import com.jobportal.model.JobApplication;
import com.jobportal.model.enums.ApplicationStatus;
import com.jobportal.repository.mapper.JobApplicationRowMapper;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JobApplicationRepository {

    private static final String BASE_SELECT = """
            SELECT a.id, a.job_id, j.title AS job_title, j.company AS company,
                   a.applicant_user_id, a.applicant_name, a.applicant_email,
                   a.phone, a.portfolio_url, a.cover_letter, a.status, a.applied_at
            FROM job_applications a
            JOIN jobs j ON a.job_id = j.id
            """;

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final JobApplicationRowMapper rowMapper;

    public JobApplicationRepository(
            JdbcTemplate jdbcTemplate,
            NamedParameterJdbcTemplate namedParameterJdbcTemplate,
            JobApplicationRowMapper rowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.rowMapper = rowMapper;
    }

    public boolean existsByJobIdAndApplicantUserId(Long jobId, Long applicantUserId) {
        String sql = "SELECT COUNT(*) FROM job_applications WHERE job_id = ? AND applicant_user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, jobId, applicantUserId);
        return count != null && count > 0;
    }

    public JobApplication save(JobApplication application) {
        LocalDateTime now = application.getAppliedAt() != null ? application.getAppliedAt() : LocalDateTime.now();
        String sql = """
                INSERT INTO job_applications (job_id, applicant_user_id, applicant_name, applicant_email, phone, portfolio_url, cover_letter, status, applied_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"});
            ps.setLong(1, application.getJobId());
            ps.setLong(2, application.getApplicantUserId());
            ps.setString(3, application.getApplicantName());
            ps.setString(4, application.getApplicantEmail());
            ps.setString(5, application.getPhone());
            ps.setString(6, application.getPortfolioUrl());
            ps.setString(7, application.getCoverLetter());
            ps.setString(8, application.getStatus().name());
            ps.setTimestamp(9, Timestamp.valueOf(now));
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            return findById(generatedId.longValue()).orElse(application);
        }
        application.setAppliedAt(now);
        return application;
    }

    public Optional<JobApplication> findById(Long id) {
        String sql = BASE_SELECT + " WHERE a.id = ?";
        return jdbcTemplate.query(sql, rowMapper, id).stream().findFirst();
    }

    public List<JobApplication> findByApplicantUserId(Long userId) {
        String sql = BASE_SELECT + " WHERE a.applicant_user_id = ? ORDER BY a.applied_at DESC, a.id DESC";
        return jdbcTemplate.query(sql, rowMapper, userId);
    }

    public List<JobApplication> findAllWithFilters(Long jobId, ApplicationStatus status) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (jobId != null) {
            sql.append(" AND a.job_id = :jobId");
            params.addValue("jobId", jobId);
        }
        if (status != null) {
            sql.append(" AND a.status = :status");
            params.addValue("status", status.name());
        }

        sql.append(" ORDER BY a.applied_at DESC, a.id DESC");
        return namedParameterJdbcTemplate.query(sql.toString(), params, rowMapper);
    }

    public int updateStatus(Long id, ApplicationStatus status) {
        String sql = "UPDATE job_applications SET status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, status.name(), id);
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM job_applications WHERE id = ?", id);
    }

    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM job_applications", Long.class);
        return count != null ? count : 0L;
    }

    public Map<String, Long> countByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            counts.put(status.name(), 0L);
        }
        String sql = "SELECT status, COUNT(*) AS total FROM job_applications GROUP BY status";
        jdbcTemplate.query(sql, rs -> {
            counts.put(rs.getString("status"), rs.getLong("total"));
        });
        return counts;
    }
}
