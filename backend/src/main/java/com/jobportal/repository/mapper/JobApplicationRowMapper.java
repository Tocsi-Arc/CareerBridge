package com.jobportal.repository.mapper;

import com.jobportal.model.JobApplication;
import com.jobportal.model.enums.ApplicationStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class JobApplicationRowMapper implements RowMapper<JobApplication> {

    @Override
    public JobApplication mapRow(ResultSet rs, int rowNum) throws SQLException {
        JobApplication application = new JobApplication();
        application.setId(rs.getLong("id"));
        application.setJobId(rs.getLong("job_id"));
        application.setJobTitle(rs.getString("job_title"));
        application.setCompany(rs.getString("company"));
        application.setApplicantUserId(rs.getLong("applicant_user_id"));
        application.setApplicantName(rs.getString("applicant_name"));
        application.setApplicantEmail(rs.getString("applicant_email"));
        application.setPhone(rs.getString("phone"));
        application.setPortfolioUrl(rs.getString("portfolio_url"));
        application.setCoverLetter(rs.getString("cover_letter"));
        application.setStatus(ApplicationStatus.valueOf(rs.getString("status")));
        Timestamp appliedAt = rs.getTimestamp("applied_at");
        application.setAppliedAt(appliedAt != null ? appliedAt.toLocalDateTime() : null);
        return application;
    }
}
