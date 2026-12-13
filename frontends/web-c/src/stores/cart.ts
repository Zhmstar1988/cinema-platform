import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { screeningApi } from '@/api/screening';
import { ElMessage } from 'element-plus';

export interface SeatInfo {
  id: number;
  row: number;
  col: number;
  label: string;
  type: 'NORMAL' | 'PREMIUM' | 'VIP';
  status: 'AVAILABLE' | 'SOLD' | 'RESERVED' | 'SELECTED';
  price: number;
}

const RESERVE_DURATION = 15 * 60 * 1000; // 15min

export const useCartStore = defineStore('cart', () => {
  const screeningId = ref<number | null>(null);
  const screeningInfo = ref<any>(null);
  const selectedSeats = ref<SeatInfo[]>([]);
  const expiresAt = ref<number>(0);
  const timerInterval = ref<number | null>(null);

  const totalPrice = computed(() =>
    selectedSeats.value.reduce((sum, s) => sum + (s.price || 0), 0),
  );
  const remainingMs = computed(() => Math.max(0, expiresAt.value - Date.now()));
  const isExpired = computed(() => remainingMs.value === 0 && selectedSeats.value.length > 0);

  function startTimer() {
    stopTimer();
    if (selectedSeats.value.length === 0) return;
    expiresAt.value = Date.now() + RESERVE_DURATION;
    timerInterval.value = window.setInterval(() => {
      if (Date.now() >= expiresAt.value) {
        release();
        ElMessage.warning('座位预订已超时，请重新选择');
      }
    }, 1000);
  }

  function stopTimer() {
    if (timerInterval.value) {
      clearInterval(timerInterval.value);
      timerInterval.value = null;
    }
  }

  async function holdSeats(sid: number, seats: SeatInfo[]) {
    screeningId.value = sid;
    selectedSeats.value = seats.map((s) => ({ ...s, status: 'SELECTED' }));
    try {
      await screeningApi.holdSeats(sid, seats.map((s) => s.id));
    } catch {
      // 后端 hold 失败，仍然在前端展示
    }
    startTimer();
  }

  function toggleSeat(seat: SeatInfo) {
    const idx = selectedSeats.value.findIndex((s) => s.id === seat.id);
    if (idx >= 0) {
      selectedSeats.value.splice(idx, 1);
    } else {
      if (seat.status === 'SOLD') {
        ElMessage.warning('该座位已售出');
        return;
      }
      if (selectedSeats.value.length >= 8) {
        ElMessage.warning('单次最多选 8 个座位');
        return;
      }
      selectedSeats.value.push({ ...seat, status: 'SELECTED' });
    }
    if (selectedSeats.value.length > 0) {
      // 重新启动计时器
      expiresAt.value = Date.now() + RESERVE_DURATION;
      if (!timerInterval.value) startTimer();
    }
  }

  async function release() {
    stopTimer();
    if (screeningId.value && selectedSeats.value.length > 0) {
      try {
        await screeningApi.releaseSeats(
          screeningId.value,
          selectedSeats.value.map((s) => s.id),
        );
      } catch { /* ignore */ }
    }
    clear();
  }

  function clear() {
    stopTimer();
    screeningId.value = null;
    screeningInfo.value = null;
    selectedSeats.value = [];
    expiresAt.value = 0;
  }

  return {
    screeningId, screeningInfo, selectedSeats, expiresAt,
    totalPrice, remainingMs, isExpired,
    holdSeats, toggleSeat, release, clear, startTimer, stopTimer,
  };
});
