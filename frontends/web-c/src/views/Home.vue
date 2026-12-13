<template>
  <div class="home-page">
    <!-- Hero Carousel -->
    <el-carousel height="360px" :interval="5000" indicator-position="outside" class="hero-carousel">
      <el-carousel-item v-for="(slide, i) in heroSlides" :key="i">
        <div class="hero-slide" :style="{ backgroundImage: `url(${slide.img})` }">
          <div class="hero-overlay">
            <h1>{{ slide.title }}</h1>
            <p>{{ slide.subtitle }}</p>
            <el-button type="primary" size="large" @click="$router.push('/movies')">立即选座</el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- Hot Movies (SSE realtime) -->
    <section class="section">
      <div class="section-header">
        <h2>🔥 实时热映</h2>
        <span class="live-dot">● LIVE</span>
        <el-button link type="primary" @click="refreshHot">刷新</el-button>
      </div>
      <MovieCard v-for="m in hotMovies" :key="m.id" :movie="m" />
      <MovieCardSkeleton v-if="loading" />
      <el-empty v-if="!loading && hotMovies.length === 0" description="暂无热映电影" />
    </section>

    <!-- Genre Filter + List -->
    <section class="section">
      <div class="section-header">
        <h2>🎬 全部电影</h2>
      </div>
      <div class="genre-chips" v-if="genres.length">
        <el-tag
          v-for="g in genres"
          :key="g"
          :type="activeGenre === g ? 'primary' : 'info'"
          class="genre-chip"
          effect="plain"
          @click="activeGenre = g"
        >{{ g }}</el-tag>
      </div>
      <div class="movie-grid">
        <MovieCard v-for="m in filteredMovies" :key="m.id" :movie="m" />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { movieApi } from '@/api/movie';
import MovieCard from '@/components/MovieCard.vue';
import MovieCardSkeleton from '@/components/MovieCardSkeleton.vue';

const hotMovies = ref<any[]>([]);
const allMovies = ref<any[]>([]);
const loading = ref(false);
const activeGenre = ref<string>('全部');
const genres = ref<string[]>(['全部', '动作', '喜剧', '爱情', '科幻', '惊悚', '动画', '剧情']);

const heroSlides = [
  { title: '2026年度巨制', subtitle: '震撼银幕，等你来看', img: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cinema%20poster%20hero%20banner%20dark%20theater&image_size=landscape_16_9' },
  { title: 'IMAX 激光厅', subtitle: '极致视觉体验', img: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=IMAX%20cinema%20laser%20screen&image_size=landscape_16_9' },
  { title: '亲子观影季', subtitle: '全家欢享优惠多多', img: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=family%20movie%20night%20popcorn&image_size=landscape_16_9' },
];

let sseTimer: number | null = null;

const filteredMovies = computed(() => {
  if (!activeGenre.value || activeGenre.value === '全部') return allMovies.value;
  return allMovies.value.filter((m: any) => (m.genres || []).includes(activeGenre.value));
});

async function refreshHot() {
  loading.value = true;
  try {
    const res = await movieApi.topHot();
    hotMovies.value = res.data || [];
  } catch {
    // mock fallback
    hotMovies.value = mockHotMovies();
  } finally {
    loading.value = false;
  }
}

function mockHotMovies() {
  return [
    { id: 1, title: '星际远征 3', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=scifi%20spaceship%20movie%20poster&image_size=square', rating: 9.2, genres: ['科幻', '动作'], duration: 148 },
    { id: 2, title: '深夜食堂 2026', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=asian%20restaurant%20movie%20poster%20warm&image_size=square', rating: 8.7, genres: ['剧情'], duration: 112 },
    { id: 3, title: '萌宠大冒险', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20puppies%20adventure%20movie&image_size=square', rating: 8.1, genres: ['喜剧', '动画'], duration: 98 },
    { id: 4, title: '速度与激情 12', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=sports%20car%20racing%20movie%20poster&image_size=square', rating: 7.9, genres: ['动作'], duration: 132 },
  ];
}

async function loadAllMovies() {
  try {
    const res = await movieApi.nowShowing();
    allMovies.value = res.data || [];
  } catch {
    allMovies.value = mockHotMovies().concat(mockHotMovies());
  }
}

onMounted(async () => {
  refreshHot();
  loadAllMovies();
  // SSE fallback: poll every 5s
  sseTimer = window.setInterval(refreshHot, 5000);
});

onUnmounted(() => {
  if (sseTimer) clearInterval(sseTimer);
});
</script>

<style lang="scss" scoped>
.home-page { .section { margin-top: 32px; } }
.section-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.section-header h2 { margin: 0; font-size: 22px; }
.live-dot { color: #f56c6c; font-weight: 700; font-size: 12px; }
.movie-grid {
  display: grid; gap: 20px;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
}
.hero-slide {
  width: 100%; height: 100%; background-size: cover; background-position: center;
  display: flex; align-items: center; justify-content: center;
  background-color: #303133;
}
.hero-overlay {
  text-align: center; color: #fff; background: rgba(0,0,0,0.5);
  padding: 40px 60px; border-radius: 16px; backdrop-filter: blur(4px);
  h1 { font-size: 40px; margin: 0 0 12px; font-weight: 800; text-shadow: 0 2px 8px rgba(0,0,0,0.6); }
  p { font-size: 18px; margin: 0 0 24px; opacity: 0.9; }
}
.genre-chips { display: flex; gap: 8px; overflow-x: auto; padding-bottom: 8px; margin-bottom: 16px; }
.genre-chip { cursor: pointer; white-space: nowrap; }
</style>
