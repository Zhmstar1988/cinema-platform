<template>
  <span class="countdown-timer" :class="{ warning: remainingMs < 60_000 }">
    <el-icon><Timer /></el-icon>
    {{ timeStr }}
  </span>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';

const props = defineProps<{
  expiresAt: number;
  onExpire?: () => void;
}>();

const emit = defineEmits<{
  (e: 'expire'): void;
}>();

const now = ref(Date.now());
let t: number | null = null;

const remainingMs = computed(() => Math.max(0, props.expiresAt - now.value));

const timeStr = computed(() => {
  const secs = Math.ceil(remainingMs.value / 1000);
  const m = Math.floor(secs / 60).toString().padStart(2, '0');
  const s = (secs % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
});

watch(remainingMs, (v) => {
  if (v === 0) {
    emit('expire');
    props.onExpire?.();
  }
});

onMounted(() => {
  t = window.setInterval(() => { now.value = Date.now(); }, 1000);
});
onUnmounted(() => {
  if (t) clearInterval(t);
});
</script>

<style lang="scss" scoped>
.countdown-timer {
  display: inline-flex; align-items: center; gap: 4px;
  font-weight: 700; font-size: 18px; font-variant-numeric: tabular-nums;
  color: #409eff; background: #ecf5ff; padding: 6px 14px; border-radius: 20px;
  &.warning { color: #f56c6c; background: #fef0f0; animation: pulse 1s infinite; }
}
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }
</style>
