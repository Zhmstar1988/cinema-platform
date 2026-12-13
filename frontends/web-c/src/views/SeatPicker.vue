<template>
  <div class="seat-picker" v-loading="loading">
    <!-- Header -->
    <div class="header">
      <div class="info">
        <h2>{{ movieInfo?.title }}</h2>
        <p>{{ screeningInfo?.startTime }} · {{ screeningInfo?.hallName }}</p>
      </div>
      <CountdownTimer
        :expires-at="cart.expiresAt"
        @expire="onExpire"
      />
    </div>

    <!-- Seat Grid -->
    <SeatGrid :seats="seatMatrix" @select="handleSelect" />

    <!-- Bottom Bar -->
    <div class="bottom-bar">
      <div class="selected-info">
        <span class="label">已选座位 ({{ cart.selectedSeats.length }})</span>
        <span class="seats-list">{{ selectedLabels }}</span>
      </div>
      <div class="price">
        合计：<span class="amount">¥{{ cart.totalPrice.toFixed(2) }}</span>
      </div>
      <el-button
        type="primary"
        :disabled="cart.selectedSeats.length === 0 || cart.isExpired"
        @click="goCheckout"
        size="large"
      >
        去支付
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import SeatGrid from '@/components/SeatGrid.vue';
import CountdownTimer from '@/components/CountdownTimer.vue';
import { useCartStore, SeatInfo } from '@/stores/cart';
import { screeningApi } from '@/api/screening';

const route = useRoute();
const router = useRouter();
const cart = useCartStore();

const loading = ref(false);
const movieInfo = ref<any>(null);
const screeningInfo = ref<any>(null);
const seatList = ref<SeatInfo[]>([]);
const seatMatrix = computed(() => {
  const rows = 12, cols = 16;
  const grid: SeatInfo[][] = [];
  let idx = 0;
  for (let r = 0; r < rows; r++) {
    const row: SeatInfo[] = [];
    for (let c = 0; c < cols; c++) {
      const seat = seatList.value[idx++] || {
        id: idx, row: r, col: c + 1, label: `${String.fromCharCode(65 + r)}${c + 1}`,
        type: 'NORMAL', status: 'AVAILABLE', price: 45,
      };
      // merge cart selected state
      const cartSelected = cart.selectedSeats.find((s) => s.id === seat.id);
      if (cartSelected) seat.status = 'SELECTED';
      row.push(seat);
    }
    grid.push(row);
  }
  return grid;
});

const selectedLabels = computed(() =>
  cart.selectedSeats.map((s) => `${s.rowLabel || String.fromCharCode(65 + s.row)}${s.col}`).join(', '),
);

function handleSelect(seat: SeatInfo) {
  cart.toggleSeat(seat);
}

function onExpire() {
  ElMessageBox.alert('座位预订已超时，请重新选择', '提示', {
    confirmButtonText: '好的',
    callback: () => {
      cart.release();
      router.push('/movies');
    },
  });
}

function goCheckout() {
  router.push('/checkout');
}

async function loadScreening() {
  loading.value = true;
  try {
    const sid = Number(route.params.id);
    const [screenRes, seatsRes] = await Promise.all([
      screeningApi.detail(sid),
      screeningApi.seats(sid).catch(() => null),
    ]);
    screeningInfo.value = screenRes.data;
    movieInfo.value = screenRes.data?.movie || { title: '电影' };
    seatList.value = seatsRes?.data || mockSeats();
    cart.holdSeats(sid, []); // 初始化计数器
  } catch {
    // mock
    movieInfo.value = { title: '示例电影' };
    screeningInfo.value = { startTime: '20:00', hallName: 'A厅' };
    seatList.value = mockSeats();
    cart.holdSeats(Number(route.params.id), []);
  } finally { loading.value = false; }
}

function mockSeats(): SeatInfo[] {
  const list: SeatInfo[] = [];
  for (let r = 0; r < 12; r++) {
    for (let c = 0; c < 16; c++) {
      let type: SeatInfo['type'] = 'NORMAL';
      let price = 45;
      if (r >= 0 && r <= 1) { type = 'VIP'; price = 120; }
      else if ((r >= 5 && r <= 6)) { type = 'PREMIUM'; price = 60; }
      // Random sold/reserved
      const rand = Math.random();
      let status: SeatInfo['status'] = 'AVAILABLE';
      if (rand < 0.15) status = 'SOLD';
      else if (rand < 0.2) status = 'RESERVED';
      list.push({
        id: r * 16 + c + 1, row: r, col: c + 1,
        label: `${String.fromCharCode(65 + r)}${c + 1}`, type, status, price,
      });
    }
  }
  return list;
}

onMounted(loadScreening);
onUnmounted(() => {
  // Don't auto-release on unmount — user may navigate between pages
});
</script>

<style lang="scss" scoped>
.seat-picker { background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.header {
  display: flex; justify-content: space-between; align-items: center;
  padding-bottom: 20px; border-bottom: 1px solid #e4e7ed; margin-bottom: 20px;
}
.header h2 { margin: 0 0 4px; font-size: 22px; }
.header p { margin: 0; color: #606266; }
.bottom-bar {
  position: sticky; bottom: 0; margin-top: 24px;
  display: flex; align-items: center; gap: 24px;
  background: #fff; padding: 16px 20px; border-radius: 12px;
  box-shadow: 0 -2px 12px rgba(0,0,0,0.08);
}
.selected-info .label { color: #909399; margin-right: 8px; }
.selected-info .seats-list { font-weight: 600; color: #303133; }
.price { margin-left: auto; font-size: 14px; color: #606266; }
.price .amount { color: #f56c6c; font-size: 22px; font-weight: 700; margin-left: 4px; }
</style>
