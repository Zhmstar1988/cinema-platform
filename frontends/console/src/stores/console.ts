import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useConsoleStore = defineStore('console', () => {
  const user = ref<any>(null);
  const collapsed = ref(false);

  function toggleCollapse() { collapsed.value = !collapsed.value; }

  async function login(username: string, password: string) {
    // mock login
    if (username && password) {
      user.value = { username, role: 'ADMIN', name: '管理员' };
      localStorage.setItem('console_user', JSON.stringify(user.value));
      return user.value;
    }
    throw new Error('用户名或密码错误');
  }

  function logout() {
    user.value = null;
    localStorage.removeItem('console_user');
  }

  function initFromStorage() {
    const cached = localStorage.getItem('console_user');
    if (cached) {
      try { user.value = JSON.parse(cached); } catch { /* ignore */ }
    }
  }

  return { user, collapsed, toggleCollapse, login, logout, initFromStorage };
});
