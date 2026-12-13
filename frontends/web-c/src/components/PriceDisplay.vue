<template>
  <div class="price-display">
    <template v-if="discount">
      <span class="member-price">¥{{ finalPrice.toFixed(2) }}</span>
      <span class="regular-price">¥{{ regularPrice.toFixed(2) }}</span>
      <el-tag size="small" type="danger" class="discount-tag">{{ discount }}折</el-tag>
    </template>
    <template v-else>
      <span class="member-price">¥{{ finalPrice.toFixed(2) }}</span>
      <el-tag v-if="isMember" size="small" type="success" class="discount-tag">会员价</el-tag>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  regularPrice: number;
  memberPrice?: number;
  discount?: number; // 7.5 -> 75%
  isMember?: boolean;
}>();

const finalPrice = computed(() => {
  if (props.memberPrice !== undefined) return props.memberPrice;
  if (props.discount) return props.regularPrice * (props.discount / 10);
  return props.regularPrice;
});
</script>

<style lang="scss" scoped>
.price-display { display: inline-flex; align-items: baseline; gap: 8px; }
.member-price { font-size: 22px; color: #f56c6c; font-weight: 700; }
.regular-price { font-size: 14px; color: #c0c4cc; text-decoration: line-through; }
.discount-tag { margin-left: 4px; }
</style>
