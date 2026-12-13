<template>
  <div class="seat-grid-wrapper">
    <div class="screen-bar">🎬 银幕 SCREEN</div>
    <div class="grid-container">
      <svg :viewBox="`0 0 ${cols * cellSize + 20} ${rows * cellSize + 20}`" class="seat-svg">
        <g :transform="`translate(10, 10)`">
          <g v-for="(row, rIdx) in seats" :key="rIdx">
            <!-- row label -->
            <text :x="-4" :y="rIdx * cellSize + cellSize * 0.75" text-anchor="end" class="row-label">
              {{ getRowLabel(rIdx) }}
            </text>
            <g
              v-for="(seat, cIdx) in row"
              :key="seat.id"
              :transform="`translate(${cIdx * cellSize + 4}, ${rIdx * cellSize + 2})`"
              class="seat-wrapper"
              @click="handleClick(seat)"
            >
              <rect
                :width="cellSize - 8"
                :height="cellSize - 8"
                :rx="4"
                :class="getSeatClass(seat)"
              />
              <text
                x="7"
                :y="cellSize * 0.65"
                class="seat-num"
                :class="{ sold: seat.status === 'SOLD' }"
              >{{ seat.col || cIdx + 1 }}</text>
            </g>
          </g>
        </g>
      </svg>
    </div>
    <div class="legend">
      <span class="legend-item"><i class="dot available" />可选</span>
      <span class="legend-item"><i class="dot selected" />已选</span>
      <span class="legend-item"><i class="dot reserved" />他人锁定</span>
      <span class="legend-item"><i class="dot sold" />已售</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { SeatInfo } from '@/stores/cart';

const props = defineProps<{
  seats: SeatInfo[][];
  rows?: number;
  cols?: number;
}>();

const emit = defineEmits<{
  (e: 'select', seat: SeatInfo): void;
}>();

const cellSize = 26;

const rows = computed(() => props.seats.length);
const cols = computed(() => props.seats[0]?.length || 16);

function getRowLabel(rIdx: number) {
  return String.fromCharCode(65 + rIdx);
}

function getSeatClass(seat: SeatInfo) {
  const status = seat.status;
  if (status === 'SOLD') return 'seat sold';
  if (status === 'RESERVED') return 'seat reserved';
  if (status === 'SELECTED') return 'seat selected';
  if (seat.type === 'VIP') return 'seat vip';
  if (seat.type === 'PREMIUM') return 'seat premium';
  return 'seat available';
}

function handleClick(seat: SeatInfo) {
  emit('select', seat);
}
</script>

<style lang="scss" scoped>
.seat-grid-wrapper { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.screen-bar {
  text-align: center; font-weight: 600; color: #409eff; letter-spacing: 4px;
  background: linear-gradient(180deg, rgba(64,158,255,0.15), transparent);
  padding: 12px 0; border-radius: 0 0 50% 50% / 0 0 12px 12px;
  margin-bottom: 20px;
}
.grid-container { overflow-x: auto; }
.seat-svg { width: 100%; max-width: 720px; height: auto; display: block; margin: 0 auto; }
.row-label { font-size: 11px; fill: #909399; font-weight: 600; }
.seat-wrapper { cursor: pointer; transition: transform 0.15s; }
.seat-wrapper:hover rect:not(.sold):not(.reserved) { filter: brightness(1.1); }
.seat-wrapper:active rect:not(.sold):not(.reserved) { transform: scale(0.95); }

.seat-num { font-size: 9px; text-anchor: middle; fill: #fff; font-weight: 600; }
.seat-num.sold { fill: #c0c4cc; }

.seat.available { fill: #67c23a; }
.seat.premium { fill: #e6a23c; }
.seat.vip { fill: #9b59b6; }
.seat.selected { fill: #409eff; stroke: #1d5fbf; stroke-width: 1.5; }
.seat.reserved { fill: #f56c6c; cursor: not-allowed; }
.seat.sold { fill: #c0c4cc; cursor: not-allowed; }

.legend { display: flex; justify-content: center; gap: 20px; margin-top: 20px; font-size: 13px; color: #606266; }
.legend-item { display: flex; align-items: center; gap: 6px; }
.dot { width: 14px; height: 14px; border-radius: 3px; display: inline-block; }
.dot.available { background: #67c23a; }
.dot.selected { background: #409eff; }
.dot.reserved { background: #f56c6c; }
.dot.sold { background: #c0c4cc; }
</style>
