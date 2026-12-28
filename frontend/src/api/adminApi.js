import { apiRequest } from './apiClient';

export const adminApi = {
  getStats() {
    return apiRequest('/admin/stats');
  },

  listJobs() {
    return apiRequest('/admin/jobs');
  },

  getJobById(id) {
    return apiRequest(`/admin/jobs/${id}`);
  },

  createJob(payload) {
    return apiRequest('/admin/jobs', {
      method: 'POST',
      body: payload,
    });
  },

  updateJob(id, payload) {
    return apiRequest(`/admin/jobs/${id}`, {
      method: 'PUT',
      body: payload,
    });
  },

  deleteJob(id) {
    return apiRequest(`/admin/jobs/${id}`, {
      method: 'DELETE',
    });
  },

  listApplications(filters = {}) {
    const params = new URLSearchParams();
    if (filters.jobId) params.set('jobId', filters.jobId);
    if (filters.status) params.set('status', filters.status);
    const query = params.toString();
    return apiRequest(`/admin/applications${query ? `?${query}` : ''}`);
  },

  updateApplicationStatus(id, status) {
    return apiRequest(`/admin/applications/${id}/status`, {
      method: 'PATCH',
      body: { status },
    });
  },
};
