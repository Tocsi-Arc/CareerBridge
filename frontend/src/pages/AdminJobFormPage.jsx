import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { adminApi } from '../api/adminApi';
import JobForm from '../components/jobs/JobForm';
import Loader from '../components/common/Loader';
import AlertBanner from '../components/common/AlertBanner';

export default function AdminJobFormPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const [initialJob, setInitialJob] = useState(null);
  const [loading, setLoading] = useState(isEdit);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!isEdit) return;
    setLoading(true);
    adminApi
      .getJobById(id)
      .then((data) => setInitialJob(data))
      .catch((err) => setError(err.message || 'Unable to load job for editing.'))
      .finally(() => setLoading(false));
  }, [id, isEdit]);

  const handleSubmit = async (payload) => {
    if (isEdit) {
      await adminApi.updateJob(id, payload);
    } else {
      await adminApi.createJob(payload);
    }
    navigate('/admin');
  };

  return (
    <section style={{ maxWidth: '760px', margin: '0 auto' }}>
      <div className="page-header">
        <div>
          <h1 className="page-title">{isEdit ? 'Edit Job Posting' : 'Post a New Job'}</h1>
          <p className="page-subtitle">Fill in the job details below.</p>
        </div>
      </div>

      <AlertBanner type="error" message={error} />

      {loading ? (
        <Loader label="Loading job..." />
      ) : (
        <JobForm
          initialValues={initialJob}
          submitLabel={isEdit ? 'Update Job' : 'Publish Job'}
          onSubmit={handleSubmit}
          onCancel={() => navigate('/admin')}
        />
      )}
    </section>
  );
}
