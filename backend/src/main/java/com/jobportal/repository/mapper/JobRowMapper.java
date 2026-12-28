package com.jobportal.repository.mapper;

import com.jobportal.model.Job;
import com.jobportal.model.enums.EmploymentType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class JobRowMapper implements RowMapper<Job> {

    @Override
    public Job mapRow(ResultSet rs, int rowNum) throws SQLException {
        Job job = new Job();
        job.setId(rs.getLong("id"));
        job.setTitle(rs.getString("title"));
        job.setCompany(rs.getString("company"));
        job.setLocation(rs.getString("location"));
        job.setEmploymentType(EmploymentType.valueOf(rs.getString("employment_type")));
        job.setSalaryRange(rs.getString("salary_range"));
        job.setDescription(rs.getString("description"));
        job.setRequirements(rs.getString("requirements"));
        job.setActive(rs.getBoolean("active"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        job.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
        return job;
    }
}
