import { apiRequest } from './apiClient';

export const authApi = {
  login(credentials) {
    return apiRequest('/auth/login', {
      method: 'POST',
      body: credentials,
    });
  },

  register(payload) {
    return apiRequest('/auth/register', {
      method: 'POST',
      body: payload,
    });
  },

  logout() {
    return apiRequest('/auth/logout', {
      method: 'POST',
    });
  },

  me() {
    return apiRequest('/auth/me');
  },
};
