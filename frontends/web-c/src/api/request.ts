import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '@/stores/auth';
import router from '@/router';

export const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

let isRefreshing = false;
let pendingRequests: Array<(token: string) => void> = [];

request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (err) => Promise.reject(err),
);

request.interceptors.response.use(
  (response: AxiosResponse) => {
    const { data } = response;
    if (data && data.code !== undefined) {
      if (data.code === 200) {
        return data;
      }
      if (data.code === 401) {
        return handle401(response.config);
      }
      ElMessage.error(data.message || '请求失败');
      return Promise.reject(new Error(data.message || '请求失败'));
    }
    return data;
  },
  async (error) => {
    if (error.response?.status === 401) {
      return handle401(error.config);
    }
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message);
    } else if (error.message) {
      ElMessage.error(error.message);
    }
    return Promise.reject(error);
  },
);

async function handle401(config: AxiosRequestConfig) {
  const authStore = useAuthStore();
  if (isRefreshing) {
    return new Promise((resolve) => {
      pendingRequests.push((newToken: string) => {
        config.headers = { ...config.headers, Authorization: `Bearer ${newToken}` };
        resolve(request(config));
      });
    });
  }
  isRefreshing = true;
  try {
    await authStore.refresh();
    const newToken = authStore.token;
    pendingRequests.forEach((cb) => cb(newToken));
    pendingRequests = [];
    config.headers = { ...config.headers, Authorization: `Bearer ${newToken}` };
    return request(config);
  } catch {
    authStore.logout();
    ElMessage.warning('登录已过期，请重新登录');
    router.push({ name: 'Login', query: { redirect: router.currentRoute.value.fullPath } });
    return Promise.reject(new Error('未授权'));
  } finally {
    isRefreshing = false;
  }
}

export default request;
