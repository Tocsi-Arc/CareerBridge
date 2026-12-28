import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import AlertBanner from '../components/common/AlertBanner';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const submitCredentials = async (targetEmail, targetPassword) => {
    setError('');
    setSubmitting(true);
    try {
      const user = await login({ email: targetEmail, password: targetPassword });
      navigate(user.role === 'ADMIN' ? '/admin' : '/');
    } catch (err) {
      setError(err.message || 'Invalid credentials.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleSubmit = (event) => {
    event.preventDefault();
    submitCredentials(email, password);
  };

  return (
    <section style={{ maxWidth: '460px', margin: '1rem auto' }}>
      <div className="card form-stack">
        <div>
          <h1 className="page-title" style={{ fontSize: '1.5rem' }}>
            Log In
          </h1>
          <p className="page-subtitle">Sign in as an Applicant or Admin.</p>
        </div>

        <AlertBanner type="error" message={error} />

        <form className="form-stack" onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label" htmlFor="login-email">
              Email
            </label>
            <input
              id="login-email"
              type="email"
              className="form-input"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="you@example.com"
            />
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="login-password">
              Password
            </label>
            <input
              id="login-password"
              type="password"
              className="form-input"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter password"
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Signing in...' : 'Log In'}
          </button>
        </form>

        <div
          style={{
            borderTop: '1px solid var(--color-border)',
            paddingTop: '1rem',
            fontSize: '0.85rem',
            color: 'var(--color-text-muted)',
          }}
        >
          <p style={{ margin: '0 0 0.5rem', fontWeight: 600 }}>Demo Accounts (Seeded):</p>
          <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              disabled={submitting}
              onClick={() => submitCredentials('applicant@jobportal.com', 'Applicant@123')}
            >
              Demo Applicant
            </button>
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              disabled={submitting}
              onClick={() => submitCredentials('admin@jobportal.com', 'Admin@123')}
            >
              Demo Admin
            </button>
          </div>
        </div>

        <p style={{ margin: 0, fontSize: '0.9rem', color: 'var(--color-text-muted)' }}>
          New applicant?{' '}
          <Link to="/register" style={{ color: 'var(--color-primary)', fontWeight: 600 }}>
            Create an account
          </Link>
        </p>
      </div>
    </section>
  );
}
