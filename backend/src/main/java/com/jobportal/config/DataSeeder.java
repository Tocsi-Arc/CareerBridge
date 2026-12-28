package com.jobportal.config;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.model.enums.EmploymentType;
import com.jobportal.model.enums.Role;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.util.PasswordEncoderUtil;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public DataSeeder(UserRepository userRepository, JobRepository jobRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedJobs();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@jobportal.com")) {
            User admin = new User();
            admin.setFullName("Portal Admin");
            admin.setEmail("admin@jobportal.com");
            admin.setPasswordHash(PasswordEncoderUtil.hash("Admin@123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        if (!userRepository.existsByEmail("applicant@jobportal.com")) {
            User applicant = new User();
            applicant.setFullName("Alex Rivera");
            applicant.setEmail("applicant@jobportal.com");
            applicant.setPasswordHash(PasswordEncoderUtil.hash("Applicant@123"));
            applicant.setRole(Role.APPLICANT);
            userRepository.save(applicant);
        }
    }

    private void seedJobs() {
        if (jobRepository.countAll() > 0) {
            return;
        }

        List<Job> sampleJobs = List.of(
                createJob(
                        "Java Spring Boot Developer",
                        "CloudScale Systems",
                        "Bengaluru, India",
                        EmploymentType.FULL_TIME,
                        "14 - 22 LPA",
                        "Design and build scalable REST APIs using Spring Boot Web MVC, JDBC, and PostgreSQL.",
                        "Java 17+, Spring Boot, SQL/PostgreSQL, REST APIs, Git"),
                createJob(
                        "Frontend React Engineer",
                        "PixelCraft Labs",
                        "Remote",
                        EmploymentType.REMOTE,
                        "12 - 18 LPA",
                        "Build responsive, accessible web interfaces in React, HTML5, CSS3, and modern JavaScript.",
                        "React 18+, JavaScript ES6+, CSS Grid/Flexbox, REST integration"),
                createJob(
                        "Full Stack Java & React Engineer",
                        "FinBridge Tech",
                        "Hyderabad, India",
                        EmploymentType.FULL_TIME,
                        "16 - 24 LPA",
                        "Own end-to-end product features across our Spring Boot backend and React frontend.",
                        "Java, Spring Web MVC, React, PostgreSQL, Unit & Integration testing"),
                createJob(
                        "Backend Intern (Java & SQL)",
                        "LaunchPad Studio",
                        "Pune, India",
                        EmploymentType.INTERNSHIP,
                        "25,000 / month",
                        "Work alongside senior engineers writing clean JDBC queries, API endpoints, and tests.",
                        "Core Java, OOP, basic SQL, eagerness to learn Spring Boot"),
                createJob(
                        "QA Automation Consultant",
                        "ShieldGuard Software",
                        "Mumbai, India",
                        EmploymentType.CONTRACT,
                        "10 - 15 LPA",
                        "Create automated API and UI regression suites for enterprise web portals.",
                        "API testing, Java or JavaScript, Selenium/Playwright, CI pipelines"));

        sampleJobs.forEach(jobRepository::save);
    }

    private Job createJob(
            String title,
            String company,
            String location,
            EmploymentType employmentType,
            String salaryRange,
            String description,
            String requirements) {
        Job job = new Job();
        job.setTitle(title);
        job.setCompany(company);
        job.setLocation(location);
        job.setEmploymentType(employmentType);
        job.setSalaryRange(salaryRange);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setActive(true);
        return job;
    }
}
