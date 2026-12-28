import { Link } from 'react-router-dom';
import { formatDate } from '../../utils/formatters';
import StatusBadge from '../common/StatusBadge';

export default function ApplicationCard({ application, onWithdraw, withdrawing }) {
  return (
    <article className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '1rem' }}>
        <div>
          <h3 style={{ margin: 0, fontSize: '1.08rem' }}>
            <Link to={`/jobs/${application.jobId}`} style={{ color: 'var(--color-primary)' }}>
              {application.jobTitle}
            </Link>
          </h3>
          <p style={{ margin: '0.2rem 0 0', color: 'var(--color-text-muted)', fontSize: '0.9rem' }}>
            {application.company} • Applied on {formatDate(application.appliedAt)}
          </p>
        </div>
        <StatusBadge status={application.status} />
      </div>

      <p style={{ margin: 0, color: 'var(--color-text-muted)', fontSize: '0.9rem' }}>
        {application.coverLetter}
      </p>

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.85rem' }}>
        <span style={{ color: 'var(--color-text-muted)' }}>
          Submitted as {application.applicantName} ({application.applicantEmail})
        </span>
        {onWithdraw && (
          <button
            type="button"
            className="btn btn-danger btn-sm"
            disabled={withdrawing}
            onClick={() => onWithdraw(application.id)}
          >
            {withdrawing ? 'Withdrawing...' : 'Withdraw'}
          </button>
        )}
      </div>
    </article>
  );
}
