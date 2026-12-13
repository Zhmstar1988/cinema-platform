import { request } from './request';

export const ticketApi = {
  list: () => request.get('/v1/ticket/list'),
  detail: (ticketId: string) => request.get(`/v1/ticket/${ticketId}`),
  verify: (ticketId: string) => request.post(`/v1/ticket/${ticketId}/verify`),
  download: (ticketId: string) => request.get(`/v1/ticket/${ticketId}/download`, { responseType: 'blob' }),
};
