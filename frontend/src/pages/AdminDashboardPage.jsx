import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { adminApi } from '../api/adminApi';
import { APPLICATION_STATUSES, formatDate, formatEmploymentType } from '../utils/formatters';
import Loader from '../components/common/Loader';
import AlertBanner from '../components/common/AlertBanner';
import StatusBadge from '../components/common/StatusBadge';
import StatusSelect from '../components/applications/StatusSelect';

export default function AdminDashboardPage() {
  const [activeTab, setActiveTab] = useState('jobs');
  const [stats, setStats] = useState(null);
  const [jobs, setJobs] = useState([]);
  const [applications, setApplications] = useState([]);
  const [statusFilter, setStatusFilter] = useState('');
  const [jobFilter, setJobFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [updatingAppId, setUpdatingAppId] = useState(null);

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [statsData, jobsData, appsData] = await Promise.all([
        adminApi.getStats(),
        adminApi.listJobs(),
        adminApi.listApplications({
          jobId: jobFilter || undefined,
          status: statusFilter || undefined,
        }),
      ]);
      setStats(statsData);
      setJobs(jobsData || []);
      setApplications(appsData || []);
    } catch (err) {
      setError(err.message || 'Failed to load admin dashboard.');
    } finally {
      setLoading(false);
    }
  }, [jobFilter, statusFilter]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const handleToggleJobActive = async (job) => {
    setError('');
    setSuccessMsg('');
    try {
      const updated = await adminApi.updateJob(job.id, {
        title: job.title,
        company: job.company,
        location: job.location,
        employmentType: job.employmentType,
        salaryRange: job.salaryRange,
        description: job.description,
        requirements: job.requirements,
        active: !job.active,
      });
      setJobs((prev) => prev.map((item) => (item.id === job.id ? updated : item)));
      const nextStats = await adminApi.getStats();
      setStats(nextStats);
      setSuccessMsg(`Job "${job.title}" marked as ${updated.active ? 'Active' : 'Closed'}.`);
    } catch (err) {
      setError(err.message || 'Failed to update job status.');
    }
  };

  const handleDeleteJob = async (job) => {
    if (!window.confirm(`Delete "${job.title}" and all its applications?`)) return;
    setError('');
    setSuccessMsg('');
    try {
      await adminApi.deleteJob(job.id);
      await loadDashboard();
      setSuccessMsg(`Deleted "${job.title}".`);
    } catch (err) {
      setError(err.message || 'Failed to delete job.');
    }
  };

  const handleStatusChange = async (applicationId, newStatus) => {
    setError('');
    setSuccessMsg('');
    setUpdatingAppId(applicationId);
    try {
      const updated = await adminApi.updateApplicationStatus(applicationId, newStatus);
      setApplications((prev) => prev.map((item) => (item.id === applicationId ? updated : item)));
      const nextStats = await adminApi.getStats();
      setStats(nextStats);
      setSuccessMsg(`Application #${applicationId} moved to ${newStatus}.`);
    } catch (err) {
      setError(err.message || 'Failed to update application status.');
    } finally {
      setUpdatingAppId(null);
    }
  };

  return (
    <section>
      <div className="page-header">
        <div>
          <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">Manage job postings and review incoming applications.</p>
        </div>
        <Link to="/admin/jobs/new" className="btn btn-primary">
          + Post New Job
        </Link>
      </div>

      <AlertBanner type="error" message={error} />
      <AlertBanner type="success" message={successMsg} />

      {stats && (
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-label">Total Jobs</div>
            <div className="stat-value">{stats.totalJobs}</div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Active Jobs</div>
            <div className="stat-value">{stats.activeJobs}</div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Total Applications</div>
            <div className="stat-value">{stats.totalApplications}</div>
          </div>
          <div className="stat-card">
            <div className="stat-label">In Interview</div>
            <div className="stat-value">{stats.statusCounts?.INTERVIEW ?? 0}</div>
          </div>
        </div>
      )}

      <div style={{ display: 'flex', gap: '0.75rem', marginBottom: '1.25rem' }}>
        <button
          type="button"
          className={`btn ${activeTab === 'jobs' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => setActiveTab('jobs')}
        >
          Manage Jobs ({jobs.length})
        </button>
        <button
          type="button"
          className={`btn ${activeTab === 'applications' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => setActiveTab('applications')}
        >
          Manage Applications ({applications.length})
        </button>
      </div>

      {loading ? (
        <Loader label="Loading dashboard data..." />
      ) : activeTab === 'jobs' ? (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
          {jobs.map((job) => (
            <article
              key={job.id}
              className="card"
              style={{
                display: 'flex',
                flexWrap: 'wrap',
                justifyContent: 'space-between',
                alignItems: 'center',
                gap: '1rem',
              }}
            >
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
                  <h3 style={{ margin: 0, fontSize: '1.05rem' }}>{job.title}</h3>
                  <span className={`badge ${job.active ? 'badge-success' : 'badge-neutral'}`}>
                    {job.active ? 'Active' : 'Closed'}
                  </span>
                </div>
                <p style={{ margin: '0.25rem 0 0', color: 'var(--color-text-muted)', fontSize: '0.88rem' }}>
                  {job.company} • {job.location} • {formatEmploymentType(job.employmentType)} • Posted{' '}
                  {formatDate(job.createdAt)}
                </p>
              </div>

              <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                <Link to={`/admin/jobs/${job.id}/edit`} className="btn btn-secondary btn-sm">
                  Edit
                </Link>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={() => handleToggleJobActive(job)}
                >
                  {job.active ? 'Close' : 'Reopen'}
                </button>
                <button
                  type="button"
                  className="btn btn-danger btn-sm"
                  onClick={() => handleDeleteJob(job)}
                >
                  Delete
                </button>
              </div>
            </article>
          ))}
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="card form-row">
            <div className="form-group">
              <label className="form-label" htmlFor="admin-job-filter">
                Filter by Job
              </label>
              <select
                id="admin-job-filter"
                className="form-select"
                value={jobFilter}
                onChange={(e) => setJobFilter(e.target.value)}
              >
                <option value="">All Jobs</option>
                {jobs.map((job) => (
                  <option key={job.id} value={job.id}>
                    {job.title} ({job.company})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="admin-status-filter">
                Filter by Status
              </label>
              <select
                id="admin-status-filter"
                className="form-select"
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
              >
                <option value="">All Statuses</option>
                {APPLICATION_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {status}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {applications.length === 0 ? (
            <div className="card" style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>
              No applications match the selected filters.
            </div>
          ) : (
            applications.map((app) => (
              <article key={app.id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                <div
                  style={{
                    display: 'flex',
                    flexWrap: 'wrap',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    gap: '0.75rem',
                  }}
                >
                  <div>
                    <h3 style={{ margin: 0, fontSize: '1.05rem' }}>
                      {app.applicantName} — <span style={{ color: 'var(--color-primary)' }}>{app.jobTitle}</span>
                    </h3>
                    <p style={{ margin: '0.2rem 0 0', color: 'var(--color-text-muted)', fontSize: '0.88rem' }}>
                      {app.applicantEmail}
                      {app.phone ? ` • ${app.phone}` : ''} • Applied {formatDate(app.appliedAt)}
                    </p>
                  </div>

                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
                    <StatusBadge status={app.status} />
                    <StatusSelect
                      value={app.status}
                      disabled={updatingAppId === app.id}
                      onChange={(newStatus) => handleStatusChange(app.id, newStatus)}
                    />
                  </div>
                </div>

                <p style={{ margin: 0, color: 'var(--color-text-muted)', fontSize: '0.9rem' }}>
                  {app.coverLetter}
                </p>

                {app.portfolioUrl && (
                  <div style={{ fontSize: '0.85rem' }}>
                    Portfolio:{' '}
                    <a
                      href={app.portfolioUrl}
                      target="_blank"
                      rel="noreferrer"
                      style={{ color: 'var(--color-primary)', textDecoration: 'underline' }}
                    >
                      {app.portfolioUrl}
                    </a>
                  </div>
                )}
              </article>
            ))
          )}
        </div>
      )}
    </section>
  );
}
