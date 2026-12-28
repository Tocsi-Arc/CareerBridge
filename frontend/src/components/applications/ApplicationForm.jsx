import { useEffect, useState } from 'react';
import { validateApplicationForm } from '../../utils/validators';
import AlertBanner from '../common/AlertBanner';

export default function ApplicationForm({ jobId, user, onSubmit }) {
  const [values, setValues] = useState({
    applicantName: user?.fullName || '',
    applicantEmail: user?.email || '',
    phone: '',
    portfolioUrl: '',
    coverLetter: '',
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (user) {
      setValues((prev) => ({
        ...prev,
        applicantName: prev.applicantName || user.fullName || '',
        applicantEmail: prev.applicantEmail || user.email || '',
      }));
    }
  }, [user]);

  const handleChange = (field) => (event) => {
    setValues((prev) => ({ ...prev, [field]: event.target.value }));
    setErrors((prev) => ({ ...prev, [field]: undefined }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setServerError('');

    const validationErrors = validateApplicationForm(values);
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setSubmitting(true);
    try {
      await onSubmit({
        jobId,
        ...values,
      });
    } catch (err) {
      setServerError(err.message || 'Failed to submit application.');
      if (err.fieldErrors) {
        setErrors(err.fieldErrors);
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="card form-stack" onSubmit={handleSubmit}>
      <h2 style={{ margin: 0, fontSize: '1.2rem' }}>Apply for this Position</h2>
      <AlertBanner type="error" message={serverError} />

      <div className="form-row">
        <div className="form-group">
          <label className="form-label" htmlFor="app-name">
            Full Name *
          </label>
          <input
            id="app-name"
            className="form-input"
            value={values.applicantName}
            onChange={handleChange('applicantName')}
          />
          {errors.applicantName && <span className="form-error">{errors.applicantName}</span>}
        </div>

        <div className="form-group">
          <label className="form-label" htmlFor="app-email">
            Email *
          </label>
          <input
            id="app-email"
            type="email"
            className="form-input"
            value={values.applicantEmail}
            onChange={handleChange('applicantEmail')}
          />
          {errors.applicantEmail && <span className="form-error">{errors.applicantEmail}</span>}
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label className="form-label" htmlFor="app-phone">
            Phone (Optional)
          </label>
          <input
            id="app-phone"
            className="form-input"
            value={values.phone}
            onChange={handleChange('phone')}
            placeholder="+91 98765 43210"
          />
        </div>

        <div className="form-group">
          <label className="form-label" htmlFor="app-portfolio">
            Portfolio / GitHub / LinkedIn (Optional)
          </label>
          <input
            id="app-portfolio"
            className="form-input"
            value={values.portfolioUrl}
            onChange={handleChange('portfolioUrl')}
            placeholder="https://github.com/username"
          />
        </div>
      </div>

      <div className="form-group">
        <label className="form-label" htmlFor="app-cover-letter">
          Cover Letter / Summary *
        </label>
        <textarea
          id="app-cover-letter"
          className="form-textarea"
          value={values.coverLetter}
          onChange={handleChange('coverLetter')}
          placeholder="Briefly highlight your relevant skills and experience (min 20 characters)..."
        />
        {errors.coverLetter && <span className="form-error">{errors.coverLetter}</span>}
      </div>

      <button type="submit" className="btn btn-primary" disabled={submitting}>
        {submitting ? 'Submitting Application...' : 'Submit Application'}
      </button>
    </form>
  );
}
