import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useMyApplications } from '../hooks/useApplications';
import ApplicationCard from '../components/applications/ApplicationCard';
import Loader from '../components/common/Loader';
import AlertBanner from '../components/common/AlertBanner';
import EmptyState from '../components/common/EmptyState';

export default function MyApplicationsPage() {
  const { applications, loading, error, withdraw } = useMyApplications(true);
  const [withdrawingId, setWithdrawingId] = useState(null);
  const [actionError, setActionError] = useState('');

  const handleWithdraw = async (id) => {
    setActionError('');
    setWithdrawingId(id);
    try {
      await withdraw(id);
    } catch (err) {
      setActionError(err.message || 'Failed to withdraw application.');
    } finally {
      setWithdrawingId(null);
    }
  };

  return (
    <section>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Applications</h1>
          <p className="page-subtitle">Track status updates for jobs you have applied to.</p>
        </div>
        <Link to="/" className="btn btn-secondary">
          Browse More Jobs
        </Link>
      </div>

      <AlertBanner type="error" message={error || actionError} />

      {loading ? (
        <Loader label="Loading your applications..." />
      ) : applications.length === 0 ? (
        <EmptyState
          title="No applications yet"
          description="Browse open positions and submit your first application."
          action={
            <Link to="/" className="btn btn-primary">
              Explore Jobs
            </Link>
          }
        />
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {applications.map((app) => (
            <ApplicationCard
              key={app.id}
              application={app}
              withdrawing={withdrawingId === app.id}
              onWithdraw={handleWithdraw}
            />
          ))}
        </div>
      )}
    </section>
  );
}
