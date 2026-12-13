<template>
  <div class="page">
    <a-card title="影厅管理（含座位图编辑器）" :bordered="false">
      <a-table :columns="columns" :data-source="data" row-key="id" :pagination="false" expandable v-model:expandedRowKeys="expandedKeys">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'seatMap'">
            <a-button size="small" type="link" @click="openEditor(record)">编辑座位图</a-button>
          </template>
        </template>
        <template #expandedRowRender="{ record }">
          <div class="seat-editor">
            <div class="editor-toolbar">
              <span>行：<a-input-number v-model:value="record.rows" :min="5" :max="20" size="small" /></span>
              <span>列：<a-input-number v-model:value="record.cols" :min="8" :max="24" size="small" /></span>
              <a-button size="small" @click="generateSeats(record)">应用</a-button>
            </div>
            <svg :viewBox="`0 0 ${record.cols * 24} ${record.rows * 24}`" class="seat-svg">
              <g v-for="(row, rIdx) in record.seats" :key="rIdx">
                <g v-for="(s, cIdx) in row" :key="cIdx" :transform="`translate(${cIdx * 24}, ${rIdx * 24})`"
                   class="seat-click" @click="toggleSeat(record, rIdx, cIdx)">
                  <rect width="20" height="20" rx="3" :class="seatClass(s)" />
                </g>
              </g>
            </svg>
            <div class="legend">
              <span><i class="norm" />普通</span><span><i class="prem" />高级</span><span><i class="vip" />VIP</span>
              <span><i class="maint" />维护中</span>
            </div>
          </div>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';

const expandedKeys = ref<number[]>([]);
const columns = [
  { title: '影厅名称', dataIndex: 'name', key: 'name' },
  { title: '所属影院', dataIndex: 'cinemaName', key: 'cinemaName' },
  { title: '类型', dataIndex: 'type', key: 'type', width: 100 },
  { title: '座位数', key: 'count', width: 100 },
  { title: '操作', key: 'seatMap', width: 140 },
];

const data = ref<any[]>([]);

function genSeats(rows: number, cols: number) {
  const arr: any[][] = [];
  for (let r = 0; r < rows; r++) {
    const row: any[] = [];
    for (let c = 0; c < cols; c++) {
      let type = 'NORMAL';
      if (r <= 1) type = 'VIP';
      else if (r >= Math.floor(rows / 2) - 1 && r <= Math.floor(rows / 2)) type = 'PREMIUM';
      row.push({ type, status: 'ACTIVE' });
    }
    arr.push(row);
  }
  return arr;
}

function generateSeats(hall: any) {
  hall.seats = genSeats(hall.rows, hall.cols);
  message.success('已生成座位图');
}

function seatClass(s: any) {
  if (s.status === 'MAINTENANCE') return 'seat-maintenance';
  if (s.type === 'VIP') return 'seat-vip';
  if (s.type === 'PREMIUM') return 'seat-premium';
  return 'seat-normal';
}

function toggleSeat(hall: any, r: number, c: number) {
  const seat = hall.seats[r][c];
  if (seat.type === 'NORMAL') seat.type = 'PREMIUM';
  else if (seat.type === 'PREMIUM') seat.type = 'VIP';
  else if (seat.type === 'VIP') seat.status = seat.status === 'MAINTENANCE' ? 'ACTIVE' : 'MAINTENANCE';
  else seat.type = 'NORMAL';
}

function openEditor(r: any) {
  expandedKeys.value = [r.id];
}

onMounted(() => {
  data.value = [
    { id: 1, name: 'A厅', cinemaName: '总店', type: 'NORMAL', rows: 12, cols: 16, seats: genSeats(12, 16) },
    { id: 2, name: 'IMAX厅', cinemaName: '总店', type: 'IMAX', rows: 10, cols: 18, seats: genSeats(10, 18) },
    { id: 3, name: 'VIP厅', cinemaName: '万达店', type: 'VIP', rows: 6, cols: 10, seats: genSeats(6, 10) },
  ];
});
</script>

<style lang="scss" scoped>
.seat-svg { width: 100%; max-width: 480px; height: auto; background: #fafafa; padding: 8px; border-radius: 8px; }
.seat-click { cursor: pointer; }
.seat-normal { fill: #52c41a; }
.seat-premium { fill: #fa8c16; }
.seat-vip { fill: #722ed1; }
.seat-maintenance { fill: #bfbfbf; }
.editor-toolbar { margin-bottom: 12px; display: flex; gap: 12px; align-items: center; }
.legend { display: flex; gap: 16px; margin-top: 12px; font-size: 12px; color: #8c8c8c; }
.legend i { width: 14px; height: 14px; display: inline-block; margin-right: 4px; border-radius: 2px; }
.legend .norm { background: #52c41a; }
.legend .prem { background: #fa8c16; }
.legend .vip { background: #722ed1; }
.legend .maint { background: #bfbfbf; }
</style>
