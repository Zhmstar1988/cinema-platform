<template>
  <div class="page">
    <a-card title="退款审核（Seata AT 异步回滚）" :bordered="false">
      <a-tabs v-model:active-key="tab">
        <a-tab-pane key="pending" tab="待审核">
          <a-table :columns="columns" :data-source="pendingList" row-key="id" :pagination="false">
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'refundAmount'">
                ¥{{ record.amount.toFixed(2) }} × {{ refundRate }}% = <strong>¥{{ (record.amount * refundRate / 100).toFixed(2) }}</strong>
              </template>
              <template v-if="column.key === 'action'">
                <a-space>
                  <a-button size="small" type="primary" @click="approve(record)">通过</a-button>
                  <a-button size="small" danger @click="reject(record)">驳回</a-button>
                </a-space>
              </template>
            </template>
          </a-table>
        </a-tab-pane>
        <a-tab-pane key="manual" tab="手动退款">
          <div class="manual-form">
            <a-input v-model:value="manualOrderId" placeholder="输入订单号" style="width:260px" />
            <a-input-number v-model:value="manualAmount" :min="0" :step="10" placeholder="退款金额" style="width:160px" />
            <a-button type="primary" :loading="refunding" @click="manualRefund">执行退款</a-button>
          </div>
          <a-progress v-if="refunding" :percent="refundProgress" :status="refundStatus" style="margin-top:16px" />
          <a-alert v-if="refundResult" :message="refundResult.message" :type="refundResult.success ? 'success' : 'error'" style="margin-top:12px" show-icon />
        </a-tab-pane>
      </a-tabs>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';

const tab = ref('pending');
const refundRate = ref(90);
const columns = [
  { title: '订单号', dataIndex: 'orderId', key: 'orderId' },
  { title: '用户', dataIndex: 'userEmail', key: 'userEmail', width: 160 },
  { title: '电影', dataIndex: 'movieTitle', key: 'movieTitle' },
  { title: '支付金额', dataIndex: 'amount', key: 'amount', width: 100 },
  { title: '退款金额预估', key: 'refundAmount', width: 180 },
  { title: '申请时间', dataIndex: 'applyTime', key: 'applyTime', width: 160 },
  { title: '操作', key: 'action', width: 160 },
];
const pendingList = ref<any[]>([]);

const manualOrderId = ref('');
const manualAmount = ref(0);
const refunding = ref(false);
const refundProgress = ref(0);
const refundStatus = ref<'active' | 'success' | 'exception'>('active');
const refundResult = ref<any>(null);

function approve(r: any) {
  message.success(`已通过 ${r.orderId} 的退款申请`);
  pendingList.value = pendingList.value.filter((x) => x.id !== r.id);
}
function reject(r: any) {
  message.warning(`已驳回 ${r.orderId}`);
  pendingList.value = pendingList.value.filter((x) => x.id !== r.id);
}
function manualRefund() {
  if (!manualOrderId.value || manualAmount.value <= 0) { message.warning('请填写完整信息'); return; }
  refunding.value = true;
  refundProgress.value = 0;
  refundStatus.value = 'active';
  refundResult.value = null;
  const steps = ['调用 payment-service 的 try', 'seat-service 释放座位', 'ticket-service 撤销电子票', 'undo_log 写入完成', '全局回滚成功'];
  let i = 0;
  const timer = setInterval(() => {
    refundProgress.value = Math.round(((i + 1) / steps.length) * 100);
    i++;
    if (i >= steps.length) {
      clearInterval(timer);
      refunding.value = false;
      refundStatus.value = 'success';
      refundResult.value = { success: true, message: '退款完成 ✅ Seata AT 异步回滚已提交' };
    }
  }, 500);
}

onMounted(() => {
  pendingList.value = [
    { id: 1, orderId: 'ORD003', userEmail: 'user3@example.com', movieTitle: '速度与激情 12', amount: 90, applyTime: '2026-12-18 23:05' },
    { id: 2, orderId: 'ORD006', userEmail: 'user6@example.com', movieTitle: '山海传说', amount: 136, applyTime: '2026-12-19 11:22' },
  ];
});
</script>

<style scoped>.manual-form { display: flex; gap: 12px; align-items: center; }</style>
