import { request } from './request';

export interface CreateOrderPayload {
  screeningId: number;
  seatIds: number[];
  paymentMethod?: 'ALIPAY' | 'WECHAT';
}

export const orderApi = {
  create: (payload: CreateOrderPayload) =>
    request.post('/v1/order/create', payload),
  pay: (orderId: string, paymentMethod: string) =>
    request.post(`/v1/order/${orderId}/pay`, { paymentMethod }),
  list: (status?: string) =>
    request.get('/v1/order/list', { params: { status } }),
  detail: (orderId: string) => request.get(`/v1/order/${orderId}`),
  refund: (orderId: string, reason?: string) =>
    request.post(`/v1/order/${orderId}/refund`, { reason }),
  cancel: (orderId: string) => request.post(`/v1/order/${orderId}/cancel`),
};
