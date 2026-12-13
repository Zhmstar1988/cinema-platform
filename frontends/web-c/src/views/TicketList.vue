<template>
  <div class="ticket-list" v-loading="loading">
    <el-empty v-if="!loading && tickets.length === 0" description="暂无电子票" />
    <div class="tickets-grid" v-else>
      <div v-for="t in tickets" :key="t.ticketId" class="ticket-card" :class="{ used: t.status === 'USED' }">
        <div class="ticket-left">
          <div class="movie-title">{{ t.movieTitle }}</div>
          <div class="screening">{{ t.screeningTime }} · {{ t.hallName }}</div>
          <div class="seats-row">座位：<strong>{{ t.seats }}</strong></div>
          <div class="ticket-no">票号：{{ t.ticketId }}</div>
          <el-tag :type="t.status === 'USED' ? 'info' : 'success'" size="small">
            {{ t.status === 'USED' ? '已使用' : '未使用' }}
          </el-tag>
        </div>
        <div class="ticket-right">
          <div class="qr-box"><div class="qr-mock">QR</div></div>
          <p class="qr-tip">扫码入场</p>
          <div class="ticket-actions">
            <el-button size="small" @click="download(t)">下载</el-button>
            <el-button size="small" type="success" v-if="t.status !== 'USED'" @click="verify(t)">验证</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { ticketApi } from '@/api/ticket';

const loading = ref(false);
const tickets = ref<any[]>([]);

async function load() {
  loading.value = true;
  try {
    const res = await ticketApi.list();
    tickets.value = res.data || mockTickets();
  } catch {
    tickets.value = mockTickets();
  } finally { loading.value = false; }
}
function mockTickets() {
  return [
    { ticketId: 'TK001', movieTitle: '星际远征 3', screeningTime: '2026-12-20 20:00', hallName: 'IMAX厅', seats: 'A10, A11', status: 'UNUSED' },
    { ticketId: 'TK002', movieTitle: '深夜食堂', screeningTime: '2026-12-21 10:00', hallName: 'A厅', seats: 'B5, B6', status: 'USED' },
  ];
}
async function download(t: any) { ElMessage.info(`下载 ${t.ticketId}.pdf`); }
async function verify(t: any) { ElMessage.success('验证通过（模拟）'); load(); }
onMounted(load);
</script>

<style lang="scss" scoped>
.ticket-list { background: #fff; border-radius: 16px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.tickets-grid { display: grid; gap: 16px; grid-template-columns: repeat(auto-fill, minmax(360px, 1fr)); }
.ticket-card {
  display: grid; grid-template-columns: 1fr 140px; gap: 16px;
  padding: 20px; border-radius: 12px; background: linear-gradient(135deg, #fff, #f5f7fa);
  border: 1px solid #e4e7ed; position: relative;
  &.used { opacity: 0.6; }
}
.ticket-left { padding-right: 16px; border-right: 2px dashed #c0c4cc; }
.movie-title { font-size: 18px; font-weight: 700; margin-bottom: 6px; }
.screening { color: #606266; font-size: 13px; margin-bottom: 12px; }
.seats-row { font-size: 14px; margin-bottom: 4px; }
.ticket-no { font-size: 12px; color: #909399; margin-bottom: 8px; font-family: monospace; }
.ticket-right { text-align: center; }
.qr-box { width: 100px; height: 100px; margin: 0 auto 6px; background: #303133; border-radius: 8px; display: flex; align-items: center; justify-content: center; }
.qr-mock { color: #fff; font-weight: 700; font-size: 20px; letter-spacing: 2px; }
.qr-tip { margin: 0 0 8px; font-size: 12px; color: #909399; }
.ticket-actions { display: flex; gap: 4px; justify-content: center; }
</style>
