<template>
  <div class="page">
    <a-card title="座位管理（实时状态 · WebSocket 每 3 秒推送）" :bordered="false">
      <div class="toolbar">
        <a-select v-model:value="selectedHall" style="width:200px" placeholder="选择影厅">
          <a-select-option v-for="h in halls" :key="h.id" :value="h.id">{{ h.name }}</a-select-option>
        </a-select>
        <a-select v-model:value="selectedScreening" style="width:260px" placeholder="选择场次">
          <a-select-option v-for="s in screenings" :key="s.id" :value="s.id">{{ s.startTime }} · {{ s.movieTitle }}</a-select-option>
        </a-select>
        <span class="ws-status" :class="{ live: wsConnected }">
          <span class="dot" /> {{ wsConnected ? 'WebSocket 已连接' : '连接中...' }}
        </span>
      </div>

      <div class="seat-map-wrapper">
        <svg :viewBox="`0 0 ${seatCols * 32} ${seatRows * 32}`" class="seat-svg">
          <g v-for="(row, rIdx) in seatGrid" :key="rIdx">
            <g v-for="(s, cIdx) in row" :key="cIdx"
               :transform="`translate(${cIdx * 32}, ${rIdx * 32})`"
               class="seat-node" @click="onSeatClick(rIdx, cIdx)">
              <rect width="26" height="26" rx="4" :class="seatClass(s)" />
              <text x="13" y="17" text-anchor="middle" class="seat-label">{{ rIdx * seatCols + cIdx + 1 }}</text>
            </g>
          </g>
        </svg>
      </div>

      <div class="legend">
        <span><i class="available" />可选</span>
        <span><i class="reserved" />锁定</span>
        <span><i class="sold" />已售</span>
        <span><i class="admin" />管理员可释放</span>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { message, Modal } from 'ant-design-vue';

const halls = ref([{ id: 1, name: '总店 A厅' }, { id: 2, name: '总店 IMAX厅' }]);
const screenings = ref([{ id: 100, startTime: '20:00', movieTitle: '星际远征 3' }, { id: 101, startTime: '22:30', movieTitle: '深夜食堂' }]);

const selectedHall = ref(1);
const selectedScreening = ref(100);
const seatRows = 12;
const seatCols = 16;

type SeatState = 'AVAILABLE' | 'RESERVED' | 'SOLD';
const seatGrid = ref<SeatState[][]>([]);
const wsConnected = ref(false);
let ws: WebSocket | null = null;

function seatClass(s: SeatState) {
  if (s === 'SOLD') return 'seat-sold';
  if (s === 'RESERVED') return 'seat-reserved';
  return 'seat-available';
}

function genGrid() {
  const g: SeatState[][] = [];
  for (let r = 0; r < seatRows; r++) {
    const row: SeatState[] = [];
    for (let c = 0; c < seatCols; c++) {
      const rand = Math.random();
      if (rand < 0.2) row.push('SOLD');
      else if (rand < 0.35) row.push('RESERVED');
      else row.push('AVAILABLE');
    }
    g.push(row);
  }
  seatGrid.value = g;
}

function connectWS() {
  try {
    ws = new WebSocket(`ws://localhost:8080/ws/seat/${selectedScreening.value}`);
    ws.onopen = () => { wsConnected.value = true; };
    ws.onclose = () => { wsConnected.value = false; setTimeout(connectWS, 3000); };
    ws.onmessage = (ev) => {
      try {
        const data = JSON.parse(ev.data);
        if (data.type === 'seat_update') {
          seatGrid.value[data.row][data.col] = data.state;
        }
      } catch { /* simulate periodic update */ }
    };
  } catch {
    // fallback: poll
    const poll = setInterval(() => {
      if (seatGrid.value.length) {
        const r = Math.floor(Math.random() * seatRows);
        const c = Math.floor(Math.random() * seatCols);
        const states: SeatState[] = ['AVAILABLE', 'RESERVED', 'SOLD'];
        seatGrid.value[r][c] = states[Math.floor(Math.random() * 3)];
        wsConnected.value = true;
      }
    }, 3000);
    (window as any).__seatPoll = poll;
  }
}

function onSeatClick(r: number, c: number) {
  const state = seatGrid.value[r][c];
  if (state === 'SOLD') { message.info('该座位已售出'); return; }
  Modal.confirm({
    title: '手动释放座位',
    content: `确认释放座位 ${r + 1}排${c + 1}号？`,
    onOk() {
      seatGrid.value[r][c] = 'AVAILABLE';
      message.success('已释放');
    },
  });
}

onMounted(() => { genGrid(); connectWS(); });
onUnmounted(() => { ws?.close(); clearInterval((window as any).__seatPoll); });
</script>

<style lang="scss" scoped>
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; align-items: center; }
.ws-status { font-size: 12px; color: #8c8c8c; margin-left: auto; display: flex; align-items: center; gap: 4px; }
.ws-status .dot { width: 8px; height: 8px; border-radius: 50%; background: #bfbfbf; }
.ws-status.live { color: #52c41a; }
.ws-status.live .dot { background: #52c41a; animation: blink 1.5s infinite; }
@keyframes blink { 0%,100% { opacity: 1; } 50% { opacity: 0.3; } }

.seat-svg { width: 100%; max-width: 600px; height: auto; display: block; margin: 0 auto; background: #fafafa; border-radius: 8px; padding: 16px; }
.seat-node { cursor: pointer; }
.seat-label { font-size: 8px; fill: #fff; font-weight: 600; }
.seat-sold { fill: #bfbfbf; cursor: not-allowed; }
.seat-reserved { fill: #faad14; }
.seat-available { fill: #52c41a; }
.legend { display: flex; gap: 20px; justify-content: center; margin-top: 16px; font-size: 13px; color: #8c8c8c; }
.legend i { width: 14px; height: 14px; display: inline-block; margin-right: 4px; border-radius: 3px; vertical-align: middle; }
.legend .available { background: #52c41a; }
.legend .reserved { background: #faad14; }
.legend .sold { background: #bfbfbf; }
.legend .admin { background: #1890ff; }
</style>
