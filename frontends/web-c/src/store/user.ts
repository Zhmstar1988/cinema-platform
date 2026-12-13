import { defineStore } from 'pinia';

interface UserState {
  token: string;
  userId: number;
  username: string;
  role: string;
  avatar: string;
  points: number;
  level: number;
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: '', userId: 0, username: '', role: '', avatar: '', points: 0, level: 1,
  }),
  persist: { key: 'cinema_user', storage: localStorage },
  getters: { isLoggedIn: (s) => !!s.token, isVip: (s) => s.level > 1 },
  actions: { logout() { Object.assign(this, { token: '', userId: 0, username: '', role: '', avatar: '', points: 0, level: 1 }); }, },
});
