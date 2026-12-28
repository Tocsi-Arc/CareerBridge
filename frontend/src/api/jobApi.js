import { apiRequest } from './apiClient';

export const jobApi = {
  listActive(filters = {}) {
    const params = new URLSearchParams();
    if (filters.keyword?.trim()) params.set('keyword', filters.keyword.trim());
    if (filters.location?.trim()) params.set('location', filters.location.trim());
    if (filters.type) params.set('type', filters.type);
    const query = params.toString();
    return apiRequest(`/jobs${query ? `?${query}` : ''}`);
  },

  getById(id) {
    return apiRequest(`/jobs/${id}`);
  },
};
