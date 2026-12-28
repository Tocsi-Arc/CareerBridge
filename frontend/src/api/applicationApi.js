import { apiRequest } from './apiClient';

export const applicationApi = {
  submit(payload) {
    return apiRequest('/applications', {
      method: 'POST',
      body: payload,
    });
  },

  listMine() {
    return apiRequest('/applications/my');
  },

  withdraw(id) {
    return apiRequest(`/applications/${id}`, {
      method: 'DELETE',
    });
  },
};
