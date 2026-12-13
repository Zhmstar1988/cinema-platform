import axios, { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse } from 'axios';
import { ElMessage } from 'element-plus';
import router from '@/router';

const instance: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 10000,
});

instance.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('cinema_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  const traceId = `web-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
  config.headers['X-Trace-Id'] = traceId;
  return config;
});

instance.interceptors.response.use(
  (resp: AxiosResponse) => {
    const { code, message, data } = resp.data;
    if (code === 200) return data;
    if (code === 401) {
      localStorage.removeItem('cinema_token');
      router.push('/login');
      return Promise.reject(new Error('未登录'));
    }
    ElMessage.error(message || '请求失败');
    return Promise.reject(new Error(message || `Error ${code}`));
  },
  (err) => {
    ElMessage.error(err.response?.data?.message || err.message || '网络异常');
    return Promise.reject(err);
  }
);

export default instance;
