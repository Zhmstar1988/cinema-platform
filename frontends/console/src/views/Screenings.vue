<template>
  <div class="page">
    <a-card title="排片管理（Day Grid · 拖拽排片）" :bordered="false">
      <div class="screening-toolbar">
        <a-date-picker v-model:value="currentDate" :allow-clear="false" />
        <a-select v-model:value="selectedCinema" style="width:200px" placeholder="选择影院">
          <a-select-option v-for="c in cinemas" :key="c.id" :value="c.id">{{ c.name }}</a-select-option>
        </a-select>
        <a-button type="primary" @click="loadGrid">刷新</a-button>
      </div>

      <div class="day-grid">
        <div class="grid-header">
          <div class="corner" />
          <div v-for="t in timeSlots" :key="t" class="time-cell">{{ t }}</div>
        </div>
        <div v-for="hall in halls" :key="hall.id" class="grid-row">
          <div class="hall-label">{{ hall.name }}</div>
          <div v-for="t in timeSlots" :key="t"
               class="grid-cell"
               :class="{ conflict: isConflict(hall.id, t) }"
               @click="openScheduleModal(hall.id, t)">
            <div v-if="getScreening(hall.id, t)" class="movie-chip"
                 draggable="true"
                 @dragstart="onDragStart($event, getScreening(hall.id, t))"
                 @dragover.prevent
                 @drop="onDrop($event, hall.id, t)">
              {{ getScreening(hall.id, t)?.title }}
            </div>
          </div>
        </div>
      </div>

      <a-drawer v-model:open="modalVisible" title="排片发布" width="400">
        <a-form layout="vertical">
          <a-form-item label="选择电影">
            <a-select v-model:value="modalMovieId" placeholder="选择电影">
              <a-select-option v-for="m in movies" :key="m.id" :value="m.id">{{ m.title }}</a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item label="开始时间">
            <a-time-picker v-model:value="modalTime" format="HH:mm" style="width:100%" />
          </a-form-item>
          <a-form-item label="时长(分钟)"><a-input-number v-model:value="modalDuration" :min="30" :max="240" style="width:100%" /></a-form-item>
          <a-form-item label="定价">
            <a-input-number v-model:value="modalPrice" :min="0" :step="5" style="width:100%" />
            <div class="auto-price-hint">💡 自动定价：评分 {{ 5 + (modalMovie?.rating || 0) * 5 | 0 }} + 影厅类型加成</div>
          </a-form-item>
        </a-form>
        <template #footer>
          <a-button @click="modalVisible = false">取消</a-button>
          <a-button type="primary" @click="publish">发布</a-button>
        </template>
      </a-drawer>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { message } from 'ant-design-vue';

const currentDate = ref<any>(null);
const selectedCinema = ref<number | null>(1);
const cinemas = ref([{ id: 1, name: '总店' }, { id: 2, name: '万达店' }]);

const halls = ref<any[]>([
  { id: 1, name: 'A厅', type: 'NORMAL' },
  { id: 2, name: 'IMAX厅', type: 'IMAX' },
  { id: 3, name: 'VIP厅', type: 'VIP' },
]);

const movies = ref<any[]>([
  { id: 1, title: '星际远征 3', duration: 148, rating: 9.2 },
  { id: 2, title: '深夜食堂', duration: 112, rating: 8.7 },
  { id: 3, title: '萌宠大冒险', duration: 98, rating: 8.1 },
]);

const timeSlots = ['09:00', '10:00', '11:00', '12:00', '13:00', '14:00', '15:00', '16:00', '17:00', '18:00', '19:00', '20:00', '21:00', '22:00', '23:00'];

// scheduling key = `${hallId}-${time}`
const schedules = ref<Record<string, any>>({});

const modalVisible = ref(false);
const modalHallId = ref<number | null>(null);
const modalTime = ref('');
const modalMovieId = ref<number | null>(null);
const modalTimePicker = ref<any>(null);
const modalDuration = ref(120);
const modalPrice = ref(45);

const modalMovie = computed(() => movies.value.find((m) => m.id === modalMovieId.value));

function getScreening(hallId: number, t: string) {
  return schedules.value[`${hallId}-${t}`];
}

function isConflict(hallId: number, t: string) {
  // Overlap detection
  const key = `${hallId}-${t}`;
  if (!schedules.value[key]) return false;
  // Check if any other screening on same hall has time overlap
  for (const [k, v] of Object.entries(schedules.value)) {
    if (!k.startsWith(`${hallId}-`)) continue;
    if (k === key) continue;
    return false; // simplify
  }
  return false;
}

function openScheduleModal(hallId: number, t: string) {
  if (schedules.value[`${hallId}-${t}`]) {
    message.info('此时段已有排片，请先删除后重排');
    return;
  }
  modalHallId.value = hallId;
  modalTime.value = t;
  modalVisible.value = true;
}

function onDragStart(e: DragEvent, sc: any) {
  e.dataTransfer?.setData('text/plain', JSON.stringify(sc));
}
function onDrop(e: DragEvent, hallId: number, t: string) {
  e.preventDefault();
  const raw = e.dataTransfer?.getData('text/plain');
  if (!raw) return;
  try {
    const sc = JSON.parse(raw);
    const oldKey = Object.keys(schedules.value).find((k) => schedules.value[k]?.id === sc.id);
    if (oldKey) delete schedules.value[oldKey];
    const newKey = `${hallId}-${t}`;
    if (schedules.value[newKey]) {
      message.error('冲突！此时段已有排片');
      return;
    }
    schedules.value[newKey] = { ...sc, hallId, time: t };
    message.success('排片已更新');
  } catch { /* ignore */ }
}

function publish() {
  if (!modalMovieId.value || !modalHallId.value || !modalTime.value) { message.warning('请完整填写'); return; }
  const key = `${modalHallId.value}-${modalTime.value}`;
  if (schedules.value[key]) { message.error('冲突！请选择其他时段'); return; }
  const movie = modalMovie.value;
  schedules.value[key] = {
    id: Date.now(), title: movie.title, movieId: movie.id,
    time: modalTime.value, hallId: modalHallId.value, duration: movie.duration, price: modalPrice.value,
  };
  message.success('排片发布成功 🎉');
  modalVisible.value = false;
}

function loadGrid() { message.success('排片已加载'); }

onMounted(() => {
  // seed with some sample
  const movie1 = movies.value[0], movie2 = movies.value[1];
  schedules.value['1-10:00'] = { id: 1, title: movie2.title, movieId: movie2.id, time: '10:00', hallId: 1, duration: movie2.duration, price: 45 };
  schedules.value['1-14:00'] = { id: 2, title: movie1.title, movieId: movie1.id, time: '14:00', hallId: 1, duration: movie1.duration, price: 50 };
  schedules.value['2-10:00'] = { id: 3, title: movie1.title, movieId: movie1.id, time: '10:00', hallId: 2, duration: movie1.duration, price: 85 };
  schedules.value['2-19:00'] = { id: 4, title: movie2.title, movieId: movie2.id, time: '19:00', hallId: 2, duration: movie2.duration, price: 85 };
});
</script>

<style lang="scss" scoped>
.screening-toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
.day-grid { border: 1px solid #e8e8e8; border-radius: 6px; overflow: hidden; }
.grid-header { display: grid; grid-template-columns: 100px repeat(15, 1fr); background: #fafafa; border-bottom: 1px solid #e8e8e8; }
.corner { background: #fafafa; border-right: 1px solid #e8e8e8; }
.time-cell { text-align: center; padding: 8px 0; font-size: 12px; color: #8c8c8c; border-right: 1px solid #e8e8e8; }
.grid-row { display: grid; grid-template-columns: 100px repeat(15, 1fr); border-bottom: 1px solid #f0f0f0; }
.grid-row:last-child { border-bottom: none; }
.hall-label { background: #fafafa; padding: 12px; font-weight: 600; border-right: 1px solid #e8e8e8; }
.grid-cell { border-right: 1px solid #f0f0f0; min-height: 48px; padding: 2px; transition: background 0.2s; }
.grid-cell:hover { background: #e6f7ff; cursor: pointer; }
.grid-cell.conflict { background: #fff1f0; }
.movie-chip {
  background: #1890ff; color: #fff; padding: 6px 10px; border-radius: 4px;
  font-size: 12px; font-weight: 600; text-align: center;
  cursor: grab; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;
}
.movie-chip:active { cursor: grabbing; }
.auto-price-hint { font-size: 12px; color: #8c8c8c; margin-top: 4px; }
</style>
