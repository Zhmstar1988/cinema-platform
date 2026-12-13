import { defineStore } from 'pinia';
interface ConsoleState { token: string; username: string; role: string; permissions: string[]; }
export const useConsoleStore = defineStore('console', {
  state: (): ConsoleState => ({ token: '', username: '', role: '', permissions: [] }),
  persist: { key: 'cinema_console', storage: localStorage },
  actions: { logout() { this.token = ''; this.username = ''; this.role = ''; this.permissions = []; } },
});
