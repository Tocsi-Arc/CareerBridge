package com.jobportal;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JobPortalApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicJobsAndSecurityGuardsWork() throws Exception {
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));

        mockMvc.perform(get("/api/applications/my"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void applicantAndAdminEndToEndFlow() throws Exception {
        // 1. Login as seeded applicant
        MockHttpSession applicantSession = login("applicant@jobportal.com", "Applicant@123");

        // Applicant cannot access admin endpoints
        mockMvc.perform(get("/api/admin/jobs").session(applicantSession))
                .andExpect(status().isForbidden());

        // Fetch first active job id
        MvcResult jobsResult = mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode jobsArray = objectMapper.readTree(jobsResult.getResponse().getContentAsString());
        long targetJobId = jobsArray.get(0).get("id").asLong();

        // Submit application
        String applyJson = """
                {
                  "jobId": %d,
                  "applicantName": "Alex Rivera",
                  "applicantEmail": "applicant@jobportal.com",
                  "phone": "9999999999",
                  "portfolioUrl": "https://github.com/alex",
                  "coverLetter": "I have strong Java, Spring Boot, JDBC, PostgreSQL, and React experience."
                }
                """.formatted(targetJobId);

        MvcResult applyResult = mockMvc.perform(post("/api/applications")
                        .session(applicantSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn();

        long applicationId = objectMapper.readTree(applyResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Duplicate application returns 409 Conflict
        mockMvc.perform(post("/api/applications")
                        .session(applicantSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyJson))
                .andExpect(status().isConflict());

        // Applicant sees their application
        mockMvc.perform(get("/api/applications/my").session(applicantSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(applicationId));

        // 2. Login as seeded admin
        MockHttpSession adminSession = login("admin@jobportal.com", "Admin@123");

        // Admin updates application status
        mockMvc.perform(patch("/api/admin/applications/" + applicationId + "/status")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INTERVIEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        // Admin creates, updates, and deletes a job
        String newJobJson = """
                {
                  "title": "Platform Engineer",
                  "company": "TestCorp",
                  "location": "Remote",
                  "employmentType": "REMOTE",
                  "salaryRange": "18 LPA",
                  "description": "Manage Tomcat and PostgreSQL infrastructure.",
                  "requirements": "Java, PostgreSQL, Linux",
                  "active": true
                }
                """;
        MvcResult createJobResult = mockMvc.perform(post("/api/admin/jobs")
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newJobJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Platform Engineer"))
                .andReturn();

        long createdJobId = objectMapper.readTree(createJobResult.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(put("/api/admin/jobs/" + createdJobId)
                        .session(adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newJobJson.replace("Platform Engineer", "Senior Platform Engineer")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Senior Platform Engineer"));

        mockMvc.perform(get("/api/admin/stats").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalJobs").value(greaterThanOrEqualTo(6)));

        mockMvc.perform(delete("/api/admin/jobs/" + createdJobId).session(adminSession))
                .andExpect(status().isNoContent());

        // Applicant withdraws application
        mockMvc.perform(delete("/api/applications/" + applicationId).session(applicantSession))
                .andExpect(status().isNoContent());
    }

    @Test
    void registrationValidationFilteringAndOwnershipRules() throws Exception {
        // Validation error returns 400 with fieldErrors
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"email\":\"bad-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        // Register a new applicant
        String regPayload = """
                {"fullName": "Sam Taylor", "email": "sam.taylor@example.com", "password": "Password123"}
                """;
        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("APPLICANT"))
                .andReturn();
        MockHttpSession samSession = (MockHttpSession) regResult.getRequest().getSession(false);

        // Duplicate registration returns 409
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regPayload))
                .andExpect(status().isConflict());

        // Filter jobs by keyword & type
        mockMvc.perform(get("/api/jobs")
                        .param("keyword", "Spring Boot")
                        .param("type", "FULL_TIME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // Sam applies to job, then another applicant cannot withdraw Sam's application (403)
        MvcResult jobsResult = mockMvc.perform(get("/api/jobs")).andReturn();
        long targetJobId = objectMapper.readTree(jobsResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        String applyJson = """
                {
                  "jobId": %d,
                  "applicantName": "Sam Taylor",
                  "applicantEmail": "sam.taylor@example.com",
                  "coverLetter": "Excited to contribute to your backend and frontend engineering team."
                }
                """.formatted(targetJobId);

        MvcResult appResult = mockMvc.perform(post("/api/applications")
                        .session(samSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyJson))
                .andExpect(status().isCreated())
                .andReturn();
        long appId = objectMapper.readTree(appResult.getResponse().getContentAsString())
                .get("id").asLong();

        MockHttpSession otherApplicant = login("applicant@jobportal.com", "Applicant@123");
        mockMvc.perform(delete("/api/applications/" + appId).session(otherApplicant))
                .andExpect(status().isForbidden());

        // Sam withdraws own application
        mockMvc.perform(delete("/api/applications/" + appId).session(samSession))
                .andExpect(status().isNoContent());
    }

    private MockHttpSession login(String email, String password) throws Exception {
        String payload = """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
