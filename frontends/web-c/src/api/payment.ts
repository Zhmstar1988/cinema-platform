import { request } from './request';

export const paymentApi = {
  hold: (orderId: string) => request.post(`/v1/payment/${orderId}/hold`),
  confirm: (orderId: string, channel: string) =>
    request.post(`/v1/payment/${orderId}/confirm`, { channel }),
  refund: (orderId: string) => request.post(`/v1/payment/${orderId}/refund`),
  qrcode: (orderId: string, channel: 'ALIPAY' | 'WECHAT') =>
    request.get(`/v1/payment/${orderId}/qrcode`, { params: { channel } }),
};
