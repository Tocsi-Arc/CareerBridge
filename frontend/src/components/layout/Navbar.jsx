import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './Navbar.css';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/" className="navbar-brand">
          CareerBridge
        </NavLink>

        <nav className="navbar-links" aria-label="Primary Navigation">
          <NavLink to="/" end className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
            Browse Jobs
          </NavLink>

          {user?.role === 'APPLICANT' && (
            <NavLink
              to="/my-applications"
              className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
            >
              My Applications
            </NavLink>
          )}

          {user?.role === 'ADMIN' && (
            <NavLink to="/admin" className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
              Admin Dashboard
            </NavLink>
          )}
        </nav>

        <div className="navbar-user">
          {user ? (
            <>
              <span className="navbar-user-label">
                {user.fullName} ({user.role})
              </span>
              <button type="button" className="btn btn-secondary btn-sm" onClick={handleLogout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" className="btn btn-secondary btn-sm">
                Log In
              </NavLink>
              <NavLink to="/register" className="btn btn-primary btn-sm">
                Sign Up
              </NavLink>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
