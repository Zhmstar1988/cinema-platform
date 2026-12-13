<template>
  <router-link :to="`/movies/${movie.id}`" class="movie-card">
    <div class="poster-wrapper">
      <img :src="movie.posterUrl" :alt="movie.title" class="poster" loading="lazy" />
      <div class="rating-badge">
        <el-icon :size="14"><StarFilled /></el-icon>
        <span>{{ movie.rating?.toFixed(1) || '--' }}</span>
      </div>
      <div class="play-hover">立即购票</div>
    </div>
    <div class="info">
      <h3 class="title" :title="movie.title">{{ movie.title }}</h3>
      <div class="rating-stars">
        <span
          v-for="i in 5"
          :key="i"
          class="star"
          :class="{ filled: i <= Math.round((movie.rating || 0) / 2) }"
        >★</span>
        <span class="rating-num">{{ movie.rating?.toFixed(1) || '--' }}</span>
      </div>
      <div class="genre-chips">
        <span v-for="g in (movie.genres || []).slice(0, 3)" :key="g" class="chip">{{ g }}</span>
      </div>
      <div class="footer">
        <span class="duration">{{ movie.duration }}min</span>
        <span class="showtimes-btn">
          <el-icon><Tickets /></el-icon>
          选座购票
        </span>
      </div>
    </div>
  </router-link>
</template>

<script setup lang="ts">
defineProps<{
  movie: {
    id: number;
    title: string;
    posterUrl: string;
    rating?: number;
    genres?: string[];
    duration?: number;
  };
}>();
</script>

<style lang="scss" scoped>
.movie-card {
  display: block; background: #fff; border-radius: 12px; overflow: hidden;
  text-decoration: none; color: inherit; transition: transform 0.25s, box-shadow 0.25s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  &:hover { transform: translateY(-6px); box-shadow: 0 12px 32px rgba(0,0,0,0.15); }
}
.poster-wrapper {
  position: relative; padding-top: 140%; background: #e4e7ed; overflow: hidden;
  .poster { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
  .movie-card:hover .poster { transform: scale(1.05); }
}
.rating-badge {
  position: absolute; top: 8px; right: 8px;
  background: rgba(0,0,0,0.7); color: #ffb400; font-weight: 600;
  padding: 4px 8px; border-radius: 12px; font-size: 13px;
  display: flex; align-items: center; gap: 2px;
}
.play-hover {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: linear-gradient(transparent, rgba(64,158,255,0.85));
  color: #fff; text-align: center; padding: 10px;
  transform: translateY(100%); transition: transform 0.25s; font-weight: 600;
}
.movie-card:hover .play-hover { transform: translateY(0); }
.info { padding: 12px 14px 14px; }
.title { font-size: 16px; font-weight: 700; margin: 0 0 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.rating-stars { margin-bottom: 6px; }
.star { color: #ddd; font-size: 12px; margin-right: 2px; &.filled { color: #ffb400; } }
.rating-num { font-size: 12px; color: #909399; margin-left: 4px; }
.genre-chips { display: flex; flex-wrap: wrap; gap: 4px; margin-bottom: 8px; }
.chip { font-size: 11px; padding: 2px 8px; background: #ecf5ff; color: #409eff; border-radius: 10px; }
.footer { display: flex; justify-content: space-between; align-items: center; }
.duration { font-size: 12px; color: #909399; }
.showtimes-btn { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #409eff; font-weight: 600; }
</style>
