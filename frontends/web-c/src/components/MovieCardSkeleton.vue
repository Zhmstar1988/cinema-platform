<template>
  <div class="skeleton-grid">
    <div v-for="i in 8" :key="i" class="skeleton-card">
      <div class="skeleton-poster" />
      <div class="skeleton-info">
        <div class="skeleton-line title" />
        <div class="skeleton-line short" />
        <div class="skeleton-line chip" />
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.skeleton-grid {
  display: grid; gap: 20px;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
}
.skeleton-card {
  background: #fff; border-radius: 12px; overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.skeleton-poster {
  width: 100%; padding-top: 140%;
  background: linear-gradient(90deg, #f0f2f5 25%, #e4e7ed 50%, #f0f2f5 75%);
  background-size: 200% 100%; animation: shimmer 1.4s infinite;
}
.skeleton-info { padding: 12px; }
.skeleton-line {
  height: 14px; border-radius: 4px; margin-bottom: 8px;
  background: linear-gradient(90deg, #f0f2f5 25%, #e4e7ed 50%, #f0f2f5 75%);
  background-size: 200% 100%; animation: shimmer 1.4s infinite;
  &.title { height: 18px; width: 80%; }
  &.short { width: 50%; }
  &.chip { width: 60%; height: 12px; }
}
@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
</style>
