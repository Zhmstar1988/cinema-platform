import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { request } from '@/api/request';

interface UserInfo {
  id: number;
  email: string;
  nickname: string;
  avatar?: string;
  phone?: string;
  memberLevel?: number;
}

interface LoginLock {
  locked: boolean;
  until: number;
  failCount: number;
}

const LOCK_THRESHOLD = 5;
const LOCK_DURATION = 30 * 60 * 1000; // 30min

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(localStorage.getItem('token') || '');
  const refreshToken = ref<string>(localStorage.getItem('refreshToken') || '');
  const user = ref<UserInfo | null>(null);
  const lockInfo = ref<LoginLock>({
    locked: false,
    until: 0,
    failCount: 0,
  });

  const isLoggedIn = computed(() => !!token.value);
  const lockRemaining = computed(() => {
    if (!lockInfo.value.locked) return 0;
    return Math.max(0, lockInfo.value.until - Date.now());
  });

  function isLocked() {
    if (lockInfo.value.locked && Date.now() >= lockInfo.value.until) {
      lockInfo.value.locked = false;
      lockInfo.value.failCount = 0;
      return false;
    }
    return lockInfo.value.locked;
  }

  async function login(email: string, password: string) {
    if (isLocked()) {
      throw new Error(`账号已锁定，请 ${Math.ceil(lockRemaining.value / 1000 / 60)} 分钟后重试`);
    }
    try {
      const res = await request.post('/v1/auth/login', { email, password });
      token.value = res.data.accessToken;
      refreshToken.value = res.data.refreshToken;
      user.value = res.data.user;
      localStorage.setItem('token', res.data.accessToken);
      localStorage.setItem('refreshToken', res.data.refreshToken);
      lockInfo.value.failCount = 0;
      lockInfo.value.locked = false;
      return res.data.user;
    } catch (e: any) {
      lockInfo.value.failCount++;
      if (lockInfo.value.failCount >= LOCK_THRESHOLD) {
        lockInfo.value.locked = true;
        lockInfo.value.until = Date.now() + LOCK_DURATION;
      }
      throw e;
    }
  }

  async function register(email: string, password: string, nickname: string) {
    const res = await request.post('/v1/auth/register', { email, password, nickname });
    return res.data;
  }

  async function refresh() {
    try {
      const res = await request.post('/v1/auth/refresh', { refreshToken: refreshToken.value });
      token.value = res.data.accessToken;
      refreshToken.value = res.data.refreshToken;
      localStorage.setItem('token', res.data.accessToken);
      localStorage.setItem('refreshToken', res.data.refreshToken);
      return res.data.accessToken;
    } catch {
      logout();
      throw new Error('登录已过期');
    }
  }

  function logout() {
    token.value = '';
    refreshToken.value = '';
    user.value = null;
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
  }

  async function fetchProfile() {
    const res = await request.get('/v1/user/profile');
    user.value = res.data;
    return res.data;
  }

  return {
    token, user, lockInfo, lockRemaining,
    isLoggedIn,
    isLocked,
    login, register, refresh, logout, fetchProfile,
  };
}, {
  persist: {
    paths: ['lockInfo'],
  },
});
