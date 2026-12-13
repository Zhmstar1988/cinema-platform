import axios from 'axios';
import { message } from 'ant-design-vue';

export const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('console_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

request.interceptors.response.use(
  (res) => res.data,
  (err) => {
    message.error(err.response?.data?.message || err.message || '请求失败');
    return Promise.reject(err);
  },
);

export default request;
