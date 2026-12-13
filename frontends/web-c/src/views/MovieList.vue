<template>
  <div class="movie-list-page">
    <aside class="filter-sidebar">
      <div class="filter-block">
        <h4>分类</h4>
        <el-checkbox-group v-model="filters.genre">
          <el-checkbox v-for="g in genres" :key="g" :label="g">{{ g }}</el-checkbox>
        </el-checkbox-group>
      </div>
      <div class="filter-block">
        <h4>上映年份 ≥ {{ filters.year }}</h4>
        <el-slider v-model="filters.year" :min="2018" :max="2026" show-stops :marks="{ 2018: '', 2022: '', 2026: '' }" />
      </div>
      <div class="filter-block">
        <h4>评分 ≥ {{ filters.rating }}</h4>
        <el-slider v-model="filters.rating" :min="0" :max="10" :step="0.5" show-input size="small" />
      </div>
      <el-button type="primary" @click="applyFilters" style="width:100%">应用筛选</el-button>
      <el-button @click="resetFilters" style="width:100%; margin-top:8px">重置</el-button>
    </aside>

    <main class="list-main">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索电影 / 导演 / 演员" clearable style="width:260px" @keyup.enter="applyFilters" />
        <el-select v-model="filters.sort" style="width:180px" @change="applyFilters">
          <el-option label="评分从高到低" value="rating_desc" />
          <el-option label="票房从高到低" value="boxoffice_desc" />
          <el-option label="上映日期从新到旧" value="date_desc" />
        </el-select>
      </div>

      <div class="movie-grid">
        <MovieCard v-for="m in movies" :key="m.id" :movie="m" />
      </div>
      <MovieCardSkeleton v-if="loading && movies.length === 0" />

      <el-pagination
        v-if="total > 0"
        class="pagination"
        v-model:current-page="filters.page"
        :page-size="filters.size"
        :total="total"
        background
        layout="total, prev, pager, next"
        @current-change="applyFilters"
      />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { movieApi } from '@/api/movie';
import MovieCard from '@/components/MovieCard.vue';
import MovieCardSkeleton from '@/components/MovieCardSkeleton.vue';

const genres = ['动作', '喜剧', '爱情', '科幻', '惊悚', '动画', '剧情', '悬疑', '战争'];

const filters = reactive({
  genre: [] as string[],
  year: 2018,
  rating: 0,
  sort: 'rating_desc',
  page: 1,
  size: 12,
});
const keyword = ref('');
const movies = ref<any[]>([]);
const total = ref(0);
const loading = ref(false);

function resetFilters() {
  filters.genre = []; filters.year = 2018; filters.rating = 0;
  filters.sort = 'rating_desc'; filters.page = 1; keyword.value = '';
  applyFilters();
}

async function applyFilters() {
  loading.value = true;
  try {
    const res = await movieApi.list({
      genre: filters.genre.join(','),
      year: filters.year,
      rating: filters.rating,
      sort: filters.sort,
      page: filters.page,
      size: filters.size,
      keyword: keyword.value || undefined,
    });
    movies.value = res.data?.records || [];
    total.value = res.data?.total || 0;
  } catch {
    movies.value = [];
    total.value = 0;
  } finally { loading.value = false; }
}

onMounted(applyFilters);
</script>

<style lang="scss" scoped>
.movie-list-page { display: flex; gap: 24px; }
.filter-sidebar {
  width: 240px; background: #fff; border-radius: 12px; padding: 20px;
  height: fit-content; position: sticky; top: 80px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.filter-block { margin-bottom: 20px; }
.filter-block h4 { margin: 0 0 10px; font-size: 14px; color: #303133; }
.list-main { flex: 1; }
.toolbar { display: flex; gap: 12px; margin-bottom: 20px; justify-content: space-between; }
.movie-grid {
  display: grid; gap: 20px;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
}
.pagination { margin-top: 24px; display: flex; justify-content: center; }
</style>
