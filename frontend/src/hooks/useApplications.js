import { useCallback, useEffect, useState } from 'react';
import { applicationApi } from '../api/applicationApi';

export function useMyApplications(enabled = true) {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(enabled);
  const [error, setError] = useState('');

  const fetchApplications = useCallback(async () => {
    if (!enabled) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const data = await applicationApi.listMine();
      setApplications(data || []);
    } catch (err) {
      setError(err.message || 'Failed to load your applications.');
    } finally {
      setLoading(false);
    }
  }, [enabled]);

  useEffect(() => {
    fetchApplications();
  }, [fetchApplications]);

  const withdraw = async (id) => {
    await applicationApi.withdraw(id);
    setApplications((prev) => prev.filter((item) => item.id !== id));
  };

  return {
    applications,
    loading,
    error,
    refetch: fetchApplications,
    withdraw,
  };
}
