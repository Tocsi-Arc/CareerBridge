package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.enums.EmploymentType;
import com.jobportal.repository.mapper.JobRowMapper;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JobRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final JobRowMapper jobRowMapper;

    public JobRepository(
            JdbcTemplate jdbcTemplate,
            NamedParameterJdbcTemplate namedParameterJdbcTemplate,
            JobRowMapper jobRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.jobRowMapper = jobRowMapper;
    }

    public List<Job> findJobs(String keyword, String location, EmploymentType type, boolean activeOnly) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, title, company, location, employment_type, salary_range, description, requirements, active, created_at FROM jobs WHERE 1=1");
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (activeOnly) {
            sql.append(" AND active = TRUE");
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(title) LIKE LOWER(:keyword) OR LOWER(company) LIKE LOWER(:keyword) OR LOWER(description) LIKE LOWER(:keyword))");
            params.addValue("keyword", "%" + keyword.trim() + "%");
        }
        if (location != null && !location.isBlank()) {
            sql.append(" AND LOWER(location) LIKE LOWER(:location)");
            params.addValue("location", "%" + location.trim() + "%");
        }
        if (type != null) {
            sql.append(" AND employment_type = :employmentType");
            params.addValue("employmentType", type.name());
        }

        sql.append(" ORDER BY created_at DESC, id DESC");
        return namedParameterJdbcTemplate.query(sql.toString(), params, jobRowMapper);
    }

    public Optional<Job> findById(Long id) {
        String sql = "SELECT id, title, company, location, employment_type, salary_range, description, requirements, active, created_at FROM jobs WHERE id = ?";
        return jdbcTemplate.query(sql, jobRowMapper, id).stream().findFirst();
    }

    public Job save(Job job) {
        LocalDateTime now = job.getCreatedAt() != null ? job.getCreatedAt() : LocalDateTime.now();
        String sql = """
                INSERT INTO jobs (title, company, location, employment_type, salary_range, description, requirements, active, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"});
            ps.setString(1, job.getTitle());
            ps.setString(2, job.getCompany());
            ps.setString(3, job.getLocation());
            ps.setString(4, job.getEmploymentType().name());
            ps.setString(5, job.getSalaryRange());
            ps.setString(6, job.getDescription());
            ps.setString(7, job.getRequirements());
            ps.setBoolean(8, job.isActive());
            ps.setTimestamp(9, Timestamp.valueOf(now));
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            job.setId(generatedId.longValue());
        }
        job.setCreatedAt(now);
        return job;
    }

    public int update(Job job) {
        String sql = """
                UPDATE jobs
                SET title = ?, company = ?, location = ?, employment_type = ?, salary_range = ?, description = ?, requirements = ?, active = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(
                sql,
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getEmploymentType().name(),
                job.getSalaryRange(),
                job.getDescription(),
                job.getRequirements(),
                job.isActive(),
                job.getId());
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM jobs WHERE id = ?", id);
    }

    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM jobs", Long.class);
        return count != null ? count : 0L;
    }

    public long countActive() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM jobs WHERE active = TRUE", Long.class);
        return count != null ? count : 0L;
    }
}
