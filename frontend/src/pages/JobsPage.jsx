import JobCard from '../components/jobs/JobCard';
import JobFilterBar from '../components/jobs/JobFilterBar';
import Loader from '../components/common/Loader';
import AlertBanner from '../components/common/AlertBanner';
import EmptyState from '../components/common/EmptyState';
import { useJobs } from '../hooks/useJobs';

export default function JobsPage() {
  const { jobs, filters, setFilters, loading, error } = useJobs();

  return (
    <section>
      <div className="page-header">
        <div>
          <h1 className="page-title">Open Positions</h1>
          <p className="page-subtitle">
            Explore current opportunities and apply directly with your CareerBridge account.
          </p>
        </div>
      </div>

      <JobFilterBar initialFilters={filters} onApply={setFilters} />
      <AlertBanner type="error" message={error} />

      {loading ? (
        <Loader label="Loading open jobs..." />
      ) : jobs.length === 0 ? (
        <EmptyState
          title="No matching jobs found"
          description="Try clearing your search filters or check back later for new openings."
        />
      ) : (
        <div className="grid-2">
          {jobs.map((job) => (
            <JobCard key={job.id} job={job} />
          ))}
        </div>
      )}
    </section>
  );
}
