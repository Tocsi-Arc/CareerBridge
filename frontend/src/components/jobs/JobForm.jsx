import { useEffect, useState } from 'react';
import { EMPLOYMENT_TYPES } from '../../utils/formatters';
import { validateJobForm } from '../../utils/validators';
import AlertBanner from '../common/AlertBanner';

const EMPTY_JOB = {
  title: '',
  company: '',
  location: '',
  employmentType: 'FULL_TIME',
  salaryRange: '',
  description: '',
  requirements: '',
  active: true,
};

export default function JobForm({ initialValues, submitLabel = 'Save Job', onSubmit, onCancel }) {
  const [values, setValues] = useState(EMPTY_JOB);
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (initialValues) {
      setValues({
        title: initialValues.title || '',
        company: initialValues.company || '',
        location: initialValues.location || '',
        employmentType: initialValues.employmentType || 'FULL_TIME',
        salaryRange: initialValues.salaryRange || '',
        description: initialValues.description || '',
        requirements: initialValues.requirements || '',
        active: initialValues.active ?? true,
      });
    }
  }, [initialValues]);

  const handleChange = (field) => (event) => {
    const value = event.target.type === 'checkbox' ? event.target.checked : event.target.value;
    setValues((prev) => ({ ...prev, [field]: value }));
    setErrors((prev) => ({ ...prev, [field]: undefined }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setServerError('');
    const validationErrors = validateJobForm(values);
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setSubmitting(true);
    try {
      await onSubmit(values);
    } catch (err) {
      setServerError(err.message || 'Failed to save job.');
      if (err.fieldErrors) {
        setErrors(err.fieldErrors);
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="card form-stack" onSubmit={handleSubmit}>
      <AlertBanner type="error" message={serverError} />

      <div className="form-row">
        <div className="form-group">
          <label className="form-label" htmlFor="job-title">
            Job Title *
          </label>
          <input
            id="job-title"
            className="form-input"
            value={values.title}
            onChange={handleChange('title')}
            placeholder="e.g. Java Spring Boot Developer"
          />
          {errors.title && <span className="form-error">{errors.title}</span>}
        </div>

        <div className="form-group">
          <label className="form-label" htmlFor="job-company">
            Company *
          </label>
          <input
            id="job-company"
            className="form-input"
            value={values.company}
            onChange={handleChange('company')}
            placeholder="e.g. Acme Systems"
          />
          {errors.company && <span className="form-error">{errors.company}</span>}
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label className="form-label" htmlFor="job-location">
            Location *
          </label>
          <input
            id="job-location"
            className="form-input"
            value={values.location}
            onChange={handleChange('location')}
            placeholder="e.g. Bengaluru or Remote"
          />
          {errors.location && <span className="form-error">{errors.location}</span>}
        </div>

        <div className="form-group">
          <label className="form-label" htmlFor="job-type">
            Employment Type *
          </label>
          <select
            id="job-type"
            className="form-select"
            value={values.employmentType}
            onChange={handleChange('employmentType')}
          >
            {EMPLOYMENT_TYPES.map((item) => (
              <option key={item.value} value={item.value}>
                {item.label}
              </option>
            ))}
          </select>
          {errors.employmentType && <span className="form-error">{errors.employmentType}</span>}
        </div>
      </div>

      <div className="form-group">
        <label className="form-label" htmlFor="job-salary">
          Salary Range (Optional)
        </label>
        <input
          id="job-salary"
          className="form-input"
          value={values.salaryRange}
          onChange={handleChange('salaryRange')}
          placeholder="e.g. 12 - 18 LPA"
        />
      </div>

      <div className="form-group">
        <label className="form-label" htmlFor="job-description">
          Job Description *
        </label>
        <textarea
          id="job-description"
          className="form-textarea"
          value={values.description}
          onChange={handleChange('description')}
          placeholder="Describe responsibilities, tech stack, and role goals..."
        />
        {errors.description && <span className="form-error">{errors.description}</span>}
      </div>

      <div className="form-group">
        <label className="form-label" htmlFor="job-requirements">
          Requirements (Optional)
        </label>
        <textarea
          id="job-requirements"
          className="form-textarea"
          value={values.requirements}
          onChange={handleChange('requirements')}
          placeholder="Required skills and qualifications..."
        />
      </div>

      <label className="form-checkbox">
        <input type="checkbox" checked={values.active} onChange={handleChange('active')} />
        Accepting applications (Active listing)
      </label>

      <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end' }}>
        {onCancel && (
          <button type="button" className="btn btn-secondary" onClick={onCancel}>
            Cancel
          </button>
        )}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving...' : submitLabel}
        </button>
      </div>
    </form>
  );
}
