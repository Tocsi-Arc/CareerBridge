import { Link } from 'react-router-dom';
import { formatDate, formatEmploymentType } from '../../utils/formatters';
import './JobCard.css';

export default function JobCard({ job }) {
  return (
    <article className="card job-card">
      <div>
        <div className="job-card-header">
          <div>
            <h3 className="job-card-title">{job.title}</h3>
            <p className="job-card-company">{job.company}</p>
          </div>
          <span className="badge badge-primary">{formatEmploymentType(job.employmentType)}</span>
        </div>

        <div className="job-card-meta" style={{ marginTop: '0.65rem' }}>
          <span>📍 {job.location}</span>
          {job.salaryRange && <span>💰 {job.salaryRange}</span>}
        </div>

        <p className="job-card-desc" style={{ marginTop: '0.7rem' }}>
          {job.description}
        </p>
      </div>

      <div className="job-card-footer">
        <span>Posted {formatDate(job.createdAt)}</span>
        <Link to={`/jobs/${job.id}`} className="btn btn-primary btn-sm">
          View &amp; Apply
        </Link>
      </div>
    </article>
  );
}
