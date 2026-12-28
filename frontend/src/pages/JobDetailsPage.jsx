import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { jobApi } from '../api/jobApi';
import { applicationApi } from '../api/applicationApi';
import { useAuth } from '../context/AuthContext';
import { formatDate, formatEmploymentType } from '../utils/formatters';
import Loader from '../components/common/Loader';
import AlertBanner from '../components/common/AlertBanner';
import ApplicationForm from '../components/applications/ApplicationForm';

export default function JobDetailsPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [submitted, setSubmitted] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');
    jobApi
      .getById(id)
      .then((data) => {
        if (active) setJob(data);
      })
      .catch((err) => {
        if (active) setError(err.message || 'Unable to load job details.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [id]);

  const handleApply = async (payload) => {
    await applicationApi.submit(payload);
    setSubmitted(true);
  };

  if (loading) return <Loader label="Loading job details..." />;

  if (error) {
    return (
      <div>
        <AlertBanner type="error" message={error} />
        <Link to="/" className="btn btn-secondary">
          ← Back to Jobs
        </Link>
      </div>
    );
  }

  return (
    <section style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <div>
        <Link to="/" className="btn btn-secondary btn-sm">
          ← Back to Jobs
        </Link>
      </div>

      <article className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h1 className="page-title">{job.title}</h1>
            <p className="page-subtitle">
              {job.company} • {job.location}
              {job.salaryRange ? ` • ${job.salaryRange}` : ''}
            </p>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: '0.4rem' }}>
            <span className="badge badge-primary">{formatEmploymentType(job.employmentType)}</span>
            <span style={{ fontSize: '0.84rem', color: 'var(--color-text-muted)' }}>
              Posted {formatDate(job.createdAt)}
            </span>
          </div>
        </div>

        <hr style={{ border: 'none', borderTop: '1px solid var(--color-border)', margin: '1.25rem 0' }} />

        <h2 style={{ fontSize: '1.08rem', margin: '0 0 0.5rem' }}>Role Description</h2>
        <p style={{ margin: '0 0 1.25rem', whiteSpace: 'pre-line', color: 'var(--color-text-muted)' }}>
          {job.description}
        </p>

        {job.requirements && (
          <>
            <h2 style={{ fontSize: '1.08rem', margin: '0 0 0.5rem' }}>Requirements</h2>
            <p style={{ margin: 0, whiteSpace: 'pre-line', color: 'var(--color-text-muted)' }}>
              {job.requirements}
            </p>
          </>
        )}
      </article>

      {submitted ? (
        <div className="card">
          <AlertBanner
            type="success"
            message="Application submitted successfully! You can track its review status from My Applications."
          />
          <Link to="/my-applications" className="btn btn-primary">
            View My Applications
          </Link>
        </div>
      ) : !user ? (
        <div className="card">
          <h2 style={{ margin: '0 0 0.5rem', fontSize: '1.15rem' }}>Ready to apply?</h2>
          <p style={{ margin: '0 0 1rem', color: 'var(--color-text-muted)' }}>
            Sign in or create a free applicant account to submit your application and track status updates.
          </p>
          <div style={{ display: 'flex', gap: '0.75rem' }}>
            <Link to="/login" className="btn btn-primary">
              Log In to Apply
            </Link>
            <Link to="/register" className="btn btn-secondary">
              Create Applicant Account
            </Link>
          </div>
        </div>
      ) : user.role === 'ADMIN' ? (
        <AlertBanner
          type="info"
          message="You are logged in as an Admin. Switch to an Applicant account to submit job applications."
        />
      ) : (
        <ApplicationForm jobId={job.id} user={user} onSubmit={handleApply} />
      )}
    </section>
  );
}
