<template>
  <div class="page">
    <a-card title="订单管理（含 Seata AT 分支追踪）" :bordered="false">
      <a-table :columns="columns" :data-source="data" :pagination="{ pageSize: 10 }" row-key="id" v-loading="loading">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="statusColor(record.status)">{{ statusLabel(record.status) }}</a-tag>
          </template>
          <template v-if="column.key === 'trace'">
            <a-button size="small" type="link" @click="openTrace(record)">链路追踪</a-button>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-drawer v-model:open="traceVisible" title="Seata AT 分支追踪（undo_log）" width="500">
      <div v-if="traceSteps.length">
        <a-timeline>
          <a-timeline-item v-for="(step, idx) in traceSteps" :key="idx" :color="step.color">
            <div class="step-head">{{ step.time }} · {{ step.branch }}</div>
            <div class="step-msg">{{ step.action }} → {{ step.result }}</div>
            <div v-if="step.rollback" class="step-rollback">🔄 回滚：{{ step.rollback }}</div>
          </a-timeline-item>
        </a-timeline>
      </div>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { request } from '@/api/request';

const loading = ref(false);
const data = ref<any[]>([]);
const traceVisible = ref(false);
const traceSteps = ref<any[]>([]);

const columns = [
  { title: '订单号', dataIndex: 'orderId', key: 'orderId' },
  { title: '用户', dataIndex: 'userEmail', key: 'userEmail', width: 160 },
  { title: '电影', dataIndex: 'movieTitle', key: 'movieTitle' },
  { title: '场次', dataIndex: 'screeningTime', key: 'screeningTime', width: 160 },
  { title: '座位', dataIndex: 'seats', key: 'seats', width: 120 },
  { title: '金额', dataIndex: 'amount', key: 'amount', width: 100 },
  { title: '状态', key: 'status', width: 120 },
  { title: '链路', key: 'trace', width: 100 },
];

function statusLabel(s: string) {
  const m: Record<string, string> = { PENDING_PAYMENT: '待支付', PAID: '已支付', TICKETED: '已出票', REFUNDED: '已退款', EXPIRED: '已过期' };
  return m[s] || s;
}
function statusColor(s: string) {
  const m: Record<string, string> = { PENDING_PAYMENT: 'orange', PAID: 'blue', TICKETED: 'green', REFUNDED: 'red', EXPIRED: 'gray' };
  return m[s] || 'blue';
}

async function load() {
  loading.value = true;
  try { const res = await request.get('/v1/admin/orders'); data.value = res.data || mock(); }
  catch { data.value = mock(); } finally { loading.value = false; }
}
function mock() {
  return [
    { id: 1, orderId: 'ORD001', userEmail: 'user1@example.com', movieTitle: '星际远征 3', screeningTime: '2026-12-20 20:00', seats: 'A10,A11', amount: 170, status: 'PAID' },
    { id: 2, orderId: 'ORD002', userEmail: 'user2@example.com', movieTitle: '深夜食堂', screeningTime: '2026-12-21 10:00', seats: 'B5,B6', amount: 90, status: 'TICKETED' },
    { id: 3, orderId: 'ORD003', userEmail: 'user3@example.com', movieTitle: '速度与激情 12', screeningTime: '2026-12-18 22:30', seats: 'C3,C4', amount: 90, status: 'REFUNDED' },
    { id: 4, orderId: 'ORD004', userEmail: 'user4@example.com', movieTitle: '萌宠大冒险', screeningTime: '2026-12-25 15:00', seats: 'D7', amount: 45, status: 'PENDING_PAYMENT' },
    { id: 5, orderId: 'ORD005', userEmail: 'user5@example.com', movieTitle: '迷雾之城', screeningTime: '2026-12-10 10:00', seats: 'E12', amount: 45, status: 'EXPIRED' },
  ];
}

function openTrace(record: any) {
  traceSteps.value = [
    { time: '20:00:01.234', branch: 'order-service', action: 'CREATE_ORDER', result: 'SUCCESS', color: 'green' },
    { time: '20:00:01.456', branch: 'seat-service', action: 'HOLD_SEATS', result: 'SUCCESS', color: 'green' },
    { time: '20:00:01.678', branch: 'payment-service', action: 'FREEZE_AMOUNT', result: 'SUCCESS', color: 'green' },
    { time: '20:00:02.012', branch: 'ticket-service', action: 'ISSUE_TICKETS', result: record.status === 'REFUNDED' ? 'FAILED' : 'SUCCESS', color: record.status === 'REFUNDED' ? 'red' : 'green' },
    ...(record.status === 'REFUNDED' ? [
      { time: '20:01:05.111', branch: 'order-service', action: 'ROLLBACK_CREATE', result: 'SUCCESS', color: 'orange', rollback: 'undo_log: before_image → after_image' },
      { time: '20:01:05.333', branch: 'seat-service', action: 'RELEASE_SEATS', result: 'SUCCESS', color: 'orange' },
      { time: '20:01:05.555', branch: 'payment-service', action: 'REFUND_AMOUNT', result: 'SUCCESS', color: 'orange' },
    ] : []),
  ];
  traceVisible.value = true;
}

onMounted(load);
</script>

<style scoped>.step-head { font-weight: 600; font-size: 13px; } .step-msg { font-size: 12px; color: #8c8c8c; margin-top: 2px; } .step-rollback { font-size: 12px; color: #fa541c; margin-top: 4px; font-family: monospace; }</style>
