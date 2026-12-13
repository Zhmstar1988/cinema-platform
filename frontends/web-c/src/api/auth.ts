import { request } from './request';

export const authApi = {
  login: (email: string, password: string) =>
    request.post('/v1/auth/login', { email, password }),
  register: (email: string, password: string, nickname: string) =>
    request.post('/v1/auth/register', { email, password, nickname }),
  logout: () => request.post('/v1/auth/logout'),
  refresh: (refreshToken: string) => request.post('/v1/auth/refresh', { refreshToken }),
};
