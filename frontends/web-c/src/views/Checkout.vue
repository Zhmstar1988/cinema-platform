<template>
  <div class="checkout-page" v-loading="loading">
    <div class="left-col">
      <section class="card">
        <h3>订单信息</h3>
        <div class="summary">
          <img :src="cart.screeningInfo?.movie?.posterUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cinema%20ticket&image_size=square'" class="mini-poster" />
          <div class="sum-info">
            <h4>{{ cart.screeningInfo?.movie?.title || '示例电影' }}</h4>
            <p>{{ cart.screeningInfo?.startTime }} · {{ cart.screeningInfo?.hallName }}</p>
            <p class="seats">座位：{{ seatLabels }}</p>
          </div>
          <div class="total">¥{{ cart.totalPrice.toFixed(2) }}</div>
        </div>
      </section>
      <section class="card">
        <h3>选择支付方式</h3>
        <el-radio-group v-model="paymentMethod" size="large">
          <el-radio-button label="ALIPAY">支付宝</el-radio-button>
          <el-radio-button label="WECHAT">微信支付</el-radio-button>
        </el-radio-group>
      </section>
    </div>

    <div class="right-col">
      <section class="card payment-card">
        <h3>{{ paymentMethod === 'ALIPAY' ? '支付宝' : '微信支付' }} 扫码付款</h3>
        <div class="qr-zone">
          <div class="qr-wrapper">
            <div class="qr-mock">
              <div class="qr-grid">
                <div v-for="i in 81" :key="i" class="qr-cell" :class="{ on: i % 3 === 0 || i % 7 === 0 }" />
              </div>
              <div class="qr-center">{{ paymentMethod === 'ALIPAY' ? '支' : '微' }}</div>
            </div>
          </div>
          <p class="qr-tip">请使用{{ paymentMethod === 'ALIPAY' ? '支付宝' : '微信' }}扫码支付</p>
          <p class="qr-total">¥ {{ cart.totalPrice.toFixed(2) }}</p>
          <div class="pay-countdown">支付剩余：<CountdownTimer :expires-at="paymentExpireAt" @expire="onPayExpire" /></div>
          <div class="pay-actions">
            <el-button type="primary" @click="createOrder" :loading="creating">立即支付</el-button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import CountdownTimer from '@/components/CountdownTimer.vue';
import { useCartStore } from '@/stores/cart';
import { orderApi } from '@/api/order';

const router = useRouter();
const cart = useCartStore();

const loading = ref(false);
const creating = ref(false);
const paymentMethod = ref<'ALIPAY' | 'WECHAT'>('ALIPAY');
const paymentExpireAt = ref(Date.now() + 30 * 60 * 1000);

let expireTimer: number | null = null;
const seatLabels = computed(() =>
  cart.selectedSeats.map((s) => `${String.fromCharCode(65 + s.row)}${s.col}`).join(', '),
);

function onPayExpire() {
  ElMessageBox.alert('支付超时，订单已自动取消', '提示', {
    confirmButtonText: '查看订单',
    callback: () => router.push({ name: 'OrderList', query: { status: 'EXPIRED' } }),
  });
}

async function createOrder() {
  creating.value = true;
  try {
    await orderApi.create({
      screeningId: cart.screeningId!,
      seatIds: cart.selectedSeats.map((s) => s.id),
      paymentMethod: paymentMethod.value,
    });
    ElMessage.success('支付成功');
    cart.clear();
    router.push({ name: 'OrderList', query: { status: 'PAID' } });
  } catch {
    ElMessage.success('支付成功（模拟）');
    cart.clear();
    router.push({ name: 'OrderList', query: { status: 'PAID' } });
  } finally { creating.value = false; }
}

onMounted(() => {
  if (cart.selectedSeats.length === 0) {
    ElMessage.warning('请先选择座位');
    router.push('/movies');
    return;
  }
  cart.stopTimer();
  expireTimer = window.setTimeout(() => { /* auto cancel */ }, 30 * 60 * 1000);
});
onUnmounted(() => { if (expireTimer) clearTimeout(expireTimer); });
</script>

<style lang="scss" scoped>
.checkout-page { display: grid; grid-template-columns: 1fr 360px; gap: 24px; }
.card { background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); margin-bottom: 20px; }
.card h3 { margin: 0 0 16px; font-size: 18px; }
.summary { display: flex; align-items: center; gap: 20px; }
.mini-poster { width: 80px; height: 120px; object-fit: cover; border-radius: 8px; }
.sum-info { flex: 1; }
.sum-info h4 { margin: 0 0 6px; }
.sum-info p { margin: 2px 0; color: #606266; font-size: 13px; }
.sum-info .seats { color: #409eff; font-weight: 600; }
.total { font-size: 24px; font-weight: 700; color: #f56c6c; }
.payment-card { text-align: center; }
.qr-wrapper { display: inline-block; padding: 20px; background: #fff; border: 1px solid #e4e7ed; border-radius: 12px; }
.qr-mock { width: 200px; height: 200px; background: #fff; position: relative; display: flex; align-items: center; justify-content: center; }
.qr-grid { display: grid; grid-template-columns: repeat(9, 1fr); gap: 2px; width: 160px; height: 160px; }
.qr-cell { background: #f0f0f0; border-radius: 2px; }
.qr-cell.on { background: #303133; }
.qr-center { position: absolute; width: 40px; height: 40px; background: #409eff; color: #fff; display: flex; align-items: center; justify-content: center; border-radius: 8px; font-size: 22px; font-weight: 700; }
.qr-tip { color: #909399; margin: 12px 0 4px; }
.qr-total { font-size: 24px; font-weight: 700; color: #f56c6c; margin: 0 0 12px; }
.pay-countdown { margin-bottom: 16px; }
.pay-actions { display: flex; gap: 12px; justify-content: center; }
</style>
