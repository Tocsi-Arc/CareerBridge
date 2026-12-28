import { useCallback, useEffect, useState } from 'react';
import { jobApi } from '../api/jobApi';

export function useJobs(initialFilters = { keyword: '', location: '', type: '' }) {
  const [filters, setFilters] = useState(initialFilters);
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchJobs = useCallback(async (activeFilters) => {
    setLoading(true);
    setError('');
    try {
      const data = await jobApi.listActive(activeFilters);
      setJobs(data || []);
    } catch (err) {
      setError(err.message || 'Failed to load jobs.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchJobs(filters);
  }, [fetchJobs, filters]);

  return {
    jobs,
    filters,
    setFilters,
    loading,
    error,
    refetch: () => fetchJobs(filters),
  };
}
