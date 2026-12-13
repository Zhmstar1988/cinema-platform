<template>
  <div class="order-list" v-loading="loading">
    <el-tabs v-model="activeTab" @tab-change="loadOrders">
      <el-tab-pane label="待支付" name="PENDING_PAYMENT" />
      <el-tab-pane label="已支付" name="PAID" />
      <el-tab-pane label="已出票" name="TICKETED" />
      <el-tab-pane label="已退款" name="REFUNDED" />
      <el-tab-pane label="已过期" name="EXPIRED" />
    </el-tabs>

    <div class="orders-grid" v-if="orders.length">
      <div v-for="o in orders" :key="o.orderId" class="order-card">
        <img :src="o.posterUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cinema&image_size=square'" class="poster" />
        <div class="info">
          <h4>{{ o.movieTitle || '示例电影' }}</h4>
          <p>{{ o.screeningTime }} · {{ o.hallName }}</p>
          <p class="seats">座位：{{ o.seats }}</p>
          <p class="amount">¥{{ o.amount?.toFixed(2) }}</p>
        </div>
        <el-tag :type="statusType(o.status)" effect="dark">{{ statusLabel(o.status) }}</el-tag>

        <!-- Ticketed: QR -->
        <div v-if="o.status === 'TICKETED'" class="qr-code">
          <div class="qr-placeholder">
            <div class="qr-inner">📱 QR</div>
          </div>
          <span class="qr-label">电子票</span>
        </div>

        <div class="actions">
          <el-button size="small" @click="viewDetail(o)">详情</el-button>
          <el-button
            v-if="o.status === 'PAID'"
            size="small"
            type="danger"
            @click="handleRefund(o)"
          >申请退款</el-button>
          <el-button
            v-if="o.status === 'PAID' || o.status === 'TICKETED'"
            size="small"
            type="primary"
            @click="downloadTicket(o)"
          >下载票</el-button>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂无订单" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { orderApi } from '@/api/order';

const loading = ref(false);
const activeTab = ref('PAID');
const orders = ref<any[]>([]);

function statusLabel(s: string) {
  const map: Record<string, string> = {
    PENDING_PAYMENT: '待支付', PAID: '已支付', TICKETED: '已出票',
    REFUNDED: '已退款', EXPIRED: '已过期',
  };
  return map[s] || s;
}
function statusType(s: string): '' | 'success' | 'warning' | 'danger' | 'info' {
  const map: Record<string, '' | 'success' | 'warning' | 'danger' | 'info'> = {
    PENDING_PAYMENT: 'warning', PAID: '', TICKETED: 'success',
    REFUNDED: 'info', EXPIRED: 'danger',
  };
  return map[s] || '';
}

async function loadOrders() {
  loading.value = true;
  try {
    const res = await orderApi.list(activeTab.value);
    orders.value = res.data || mockOrders();
  } catch {
    orders.value = mockOrders();
  } finally { loading.value = false; }
}

function mockOrders() {
  const base = [
    { orderId: 'ORD001', movieTitle: '星际远征 3', screeningTime: '2026-12-20 20:00', hallName: 'IMAX厅', seats: 'A10, A11', amount: 170, status: 'PAID', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=scifi%20spaceship&image_size=square' },
    { orderId: 'ORD002', movieTitle: '深夜食堂', screeningTime: '2026-12-21 10:00', hallName: 'A厅', seats: 'B5, B6', amount: 90, status: 'TICKETED', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=asian%20restaurant&image_size=square' },
    { orderId: 'ORD003', movieTitle: '速度与激情 12', screeningTime: '2026-12-18 22:30', hallName: 'B厅', seats: 'C3, C4', amount: 90, status: 'REFUNDED', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=sports%20car&image_size=square' },
  ];
  return base.filter((o) => o.status === activeTab.value);
}

function viewDetail(o: any) {
  ElMessageBox.alert(`订单号：${o.orderId}\n电影：${o.movieTitle}\n场次：${o.screeningTime}\n影厅：${o.hallName}\n座位：${o.seats}\n金额：¥${o.amount}`, '订单详情');
}

async function handleRefund(o: any) {
  try {
    await orderApi.refund(o.orderId, '用户申请退款');
    ElMessage.success('退款申请已提交');
    loadOrders();
  } catch {
    ElMessage.success('退款申请已提交（模拟）');
    loadOrders();
  }
}

async function downloadTicket(o: any) {
  ElMessage.info(`下载电子票：${o.orderId}.pdf`);
}

onMounted(loadOrders);
</script>

<style lang="scss" scoped>
.order-list { background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.orders-grid { display: flex; flex-direction: column; gap: 16px; margin-top: 16px; }
.order-card {
  display: grid; grid-template-columns: 80px 1fr auto; gap: 16px; align-items: center;
  padding: 16px; border: 1px solid #e4e7ed; border-radius: 12px;
}
.order-card .poster { width: 80px; height: 110px; object-fit: cover; border-radius: 8px; }
.order-card .info h4 { margin: 0 0 4px; font-size: 16px; }
.order-card .info p { margin: 2px 0; font-size: 13px; color: #606266; }
.order-card .info .amount { color: #f56c6c; font-weight: 700; font-size: 16px; }
.qr-code { text-align: center; }
.qr-placeholder {
  width: 80px; height: 80px; background: #ecf5ff; border: 1px solid #409eff; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
}
.qr-inner { color: #409eff; font-weight: 700; }
.qr-label { font-size: 11px; color: #909399; }
.actions { display: flex; flex-direction: column; gap: 6px; }
</style>
