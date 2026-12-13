<template>
  <div class="movie-detail" v-loading="loading">
    <template v-if="movie">
      <!-- Hero -->
      <div class="hero">
        <img :src="movie.posterUrl" class="poster" />
        <div class="info">
          <h1>{{ movie.title }}</h1>
          <div class="rating-row">
            <el-rate v-model="movie.rating" disabled show-score text-color="#ff9900" />
          </div>
          <p class="meta">
            <span class="tag">{{ movie.genres?.join(' / ') }}</span>
            <span>{{ movie.releaseDate }} · {{ movie.duration }}分钟</span>
          </p>
          <p class="directed">导演：{{ movie.director }}</p>
          <div class="cast">
            <el-tag v-for="a in (movie.cast || []).slice(0, 6)" :key="a" class="cast-chip" effect="plain">{{ a }}</el-tag>
          </div>
          <p class="desc">{{ movie.description }}</p>
        </div>
      </div>

      <!-- Screening Selection -->
      <div class="screening-section">
        <h2>🎫 选择场次</h2>
        <div class="selector-row">
          <div class="date-picker">
            <el-date-picker
              v-model="selectedDate"
              type="date"
              placeholder="选择日期"
              :disabled-date="disablePastDates"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="hall-select">
            <el-select v-model="selectedCinema" placeholder="选择影院" @change="loadScreenings">
              <el-option v-for="c in cinemas" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </div>
        </div>

        <div class="screening-list">
          <el-empty v-if="screenings.length === 0" description="该日暂无可选场次" />
          <div
            v-for="s in screenings"
            :key="s.id"
            class="screening-card"
            @click="goSeatPicker(s.id)"
          >
            <div class="time">{{ s.startTime }}</div>
            <div class="hall">
              <el-tag :type="s.hallType === 'VIP' ? 'warning' : s.hallType === 'IMAX' ? 'danger' : 'info'">{{ s.hallName }}</el-tag>
            </div>
            <div class="price">¥{{ s.price?.toFixed(2) }}</div>
            <el-button type="primary" size="small">选座</el-button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import dayjs from 'dayjs';
import { movieApi } from '@/api/movie';
import { screeningApi } from '@/api/screening';

const route = useRoute();
const router = useRouter();

const movieId = () => route.params.id;
const movie = ref<any>(null);
const loading = ref(false);
const selectedDate = ref(dayjs().format('YYYY-MM-DD'));
const selectedCinema = ref<number | null>(null);
const cinemas = ref<any[]>([
  { id: 1, name: '小徐影城·总店' },
  { id: 2, name: '小徐影城·城东店' },
  { id: 3, name: '小徐影城·万达店' },
]);
const screenings = ref<any[]>([]);

function disablePastDates(date: Date) {
  return date.getTime() < Date.now() - 86400_000;
}

async function loadMovie() {
  loading.value = true;
  try {
    const res = await movieApi.detail(movieId());
    movie.value = res.data;
  } catch {
    movie.value = {
      id: movieId(),
      title: '示例电影',
      posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=movie%20poster%20drama%20light&image_size=portrait_4_3',
      rating: 8.5,
      genres: ['剧情', '悬疑'],
      releaseDate: '2026-01-15',
      duration: 120,
      director: '张导演',
      cast: ['演员A', '演员B', '演员C', '演员D'],
      description: '这是一部非常精彩的电影，讲述了...',
    };
  } finally { loading.value = false; }
}

async function loadScreenings() {
  try {
    const res = await screeningApi.byMovieAndDate(Number(movieId()), selectedDate.value);
    screenings.value = res.data || [];
  } catch {
    screenings.value = mockScreenings();
  }
}

function mockScreenings() {
  const times = ['10:00', '12:30', '15:00', '17:30', '20:00', '22:30'];
  return times.map((t, i) => ({
    id: 100 + i, startTime: t, hallName: ['A厅', 'B厅', 'IMAX厅', 'VIP厅', 'C厅', 'D厅'][i],
    hallType: ['NORMAL', 'NORMAL', 'IMAX', 'VIP', 'NORMAL', 'NORMAL'][i],
    price: [45, 45, 85, 120, 45, 45][i],
  }));
}

function goSeatPicker(sid: number) {
  router.push(`/screening/${sid}`);
}

onMounted(async () => {
  await loadMovie();
  loadScreenings();
});
</script>

<style lang="scss" scoped>
.movie-detail { min-height: 60vh; }
.hero {
  display: flex; gap: 32px; background: #fff; border-radius: 16px;
  overflow: hidden; box-shadow: 0 2px 12px rgba(0,0,0,0.06); padding: 24px;
}
.poster { width: 240px; height: 360px; object-fit: cover; border-radius: 12px; flex-shrink: 0; }
.info { flex: 1; }
.info h1 { font-size: 30px; margin: 0 0 12px; }
.rating-row { margin-bottom: 8px; }
.meta { color: #606266; margin: 8px 0; display: flex; align-items: center; gap: 16px; }
.tag { background: #ecf5ff; color: #409eff; padding: 2px 10px; border-radius: 10px; font-size: 13px; }
.directed { color: #606266; margin: 8px 0; }
.cast { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 12px; }
.cast-chip { font-size: 12px; }
.desc { color: #606266; line-height: 1.8; }

.screening-section { margin-top: 28px; background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.screening-section h2 { margin: 0 0 16px; }
.selector-row { display: flex; gap: 16px; margin-bottom: 20px; }
.screening-list { display: flex; flex-direction: column; gap: 10px; }
.screening-card {
  display: flex; align-items: center; gap: 16px; padding: 14px 18px;
  border: 1px solid #e4e7ed; border-radius: 10px; cursor: pointer;
  transition: border-color 0.2s, background 0.2s;
  &:hover { border-color: #409eff; background: #ecf5ff; }
}
.screening-card .time { font-size: 20px; font-weight: 700; color: #303133; width: 80px; }
.screening-card .hall { width: 100px; }
.screening-card .price { color: #f56c6c; font-weight: 600; font-size: 16px; flex: 1; }
</style>
