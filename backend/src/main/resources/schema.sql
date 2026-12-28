CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS jobs (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    company VARCHAR(150) NOT NULL,
    location VARCHAR(120) NOT NULL,
    employment_type VARCHAR(30) NOT NULL,
    salary_range VARCHAR(80),
    description TEXT NOT NULL,
    requirements TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS job_applications (
    id BIGSERIAL PRIMARY KEY,
    job_id BIGINT NOT NULL REFERENCES jobs(id) ON DELETE CASCADE,
    applicant_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    applicant_name VARCHAR(120) NOT NULL,
    applicant_email VARCHAR(160) NOT NULL,
    phone VARCHAR(40),
    portfolio_url VARCHAR(255),
    cover_letter TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'APPLIED',
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_job_applicant UNIQUE (job_id, applicant_user_id)
);

CREATE INDEX IF NOT EXISTS idx_jobs_active_created ON jobs (active, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_applications_job_id ON job_applications (job_id);
CREATE INDEX IF NOT EXISTS idx_applications_user_id ON job_applications (applicant_user_id);
