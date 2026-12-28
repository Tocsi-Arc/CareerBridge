import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="card" style={{ textAlign: 'center', padding: '2.5rem 1rem' }}>
      <h1 className="page-title">Page Not Found</h1>
      <p className="page-subtitle" style={{ marginBottom: '1.25rem' }}>
        The page you requested does not exist.
      </p>
      <Link to="/" className="btn btn-primary">
        Go to Jobs Board
      </Link>
    </div>
  );
}
