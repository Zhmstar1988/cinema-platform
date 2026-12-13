<template>
  <div class="page">
    <a-card title="数据分析（SQL 式查询构造器）" :bordered="false">
      <div class="toolbar">
        <a-radio-group v-model:value="dateRange">
          <a-radio-button value="today">今日</a-radio-button>
          <a-radio-button value="week">本周</a-radio-button>
          <a-radio-button value="month">本月</a-radio-button>
          <a-radio-button value="custom">自定义</a-radio-button>
        </a-radio-group>
        <a-range-picker v-if="dateRange === 'custom'" style="width:260px" />
      </div>
      <div class="sql-builder">
        <div class="sql-line">
          <span class="sql-kw">SELECT</span>
          <a-select v-model:value="selectCols" mode="multiple" style="width:320px">
            <a-select-option value="SUM(amount)">总票房</a-select-option>
            <a-select-option value="COUNT(*)">订单数</a-select-option>
            <a-select-option value="AVG(price)">平均票价</a-select-option>
          </a-select>
          <span class="sql-kw">FROM</span>
          <a-select v-model:value="fromTable" style="width:180px">
            <a-select-option value="orders">orders</a-select-option>
            <a-select-option value="tickets">tickets</a-select-option>
          </a-select>
        </div>
        <div class="sql-line">
          <span class="sql-kw">WHERE</span>
          <a-input v-model:value="whereClause" placeholder="status = 'PAID'" style="width:260px" />
          <span class="sql-kw">GROUP BY</span>
          <a-select v-model:value="groupBy" style="width:180px" allow-clear>
            <a-select-option value="movie_id">电影</a-select-option>
            <a-select-option value="cinema_id">影院</a-select-option>
          </a-select>
        </div>
        <div class="sql-line">
          <span class="sql-kw">ORDER BY</span>
          <a-select v-model:value="orderBy" style="width:180px">
            <a-select-option value="SUM(amount) DESC">票房降序</a-select-option>
            <a-select-option value="COUNT(*) DESC">订单数降序</a-select-option>
          </a-select>
          <a-button type="primary" @click="runQuery" style="margin-left:16px">执行查询</a-button>
          <a-button @click="exportExcel">导出 Excel</a-button>
        </div>
      </div>
      <a-table :columns="resultColumns" :data-source="resultData" :pagination="false" style="margin-top:20px" :bordered="true" row-key="name">
        <template #summary v-if="resultData.length">
          <a-table-summary fixed>
            <a-table-summary-row>
              <a-table-summary-cell :index="0" :col-span="resultColumns.length - 1" class="summary-label">合计</a-table-summary-cell>
              <a-table-summary-cell :index="resultColumns.length - 1">¥{{ totalSum.toFixed(2) }}</a-table-summary-cell>
            </a-table-summary-row>
          </a-table-summary>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { message } from 'ant-design-vue';

const dateRange = ref('week');
const selectCols = ref(['SUM(amount)', 'COUNT(*)']);
const fromTable = ref('orders');
const whereClause = ref("status = 'PAID'");
const groupBy = ref('movie_id');
const orderBy = ref('SUM(amount) DESC');
const resultData = ref<any[]>([]);
const resultColumns = ref<any[]>([]);
const totalSum = computed(() => resultData.value.reduce((s, r) => s + (r.票房 || 0), 0));

function runQuery() {
  resultColumns.value = [
    { title: '电影/分组', dataIndex: 'name', key: 'name' },
    { title: '票房 (¥)', dataIndex: '票房', key: '票房' },
    { title: '订单数', dataIndex: '订单数', key: '订单数' },
    { title: '平均票价', dataIndex: '平均票价', key: '平均票价' },
  ];
  const names = ['星际远征 3', '深夜食堂', '萌宠大冒险', '速度与激情 12', '迷雾之城', '山海传说', '暗夜骑士'];
  resultData.value = names.map((n, i) => ({
    name: n, 票房: 185000 - i * 12000, 订单数: Math.floor(2500 - i * 180), 平均票价: 65 + Math.floor(Math.random() * 20),
  }));
  message.success('查询完成（模拟执行 SQL）');
}
function exportExcel() {
  if (!resultData.value.length) { message.warning('请先执行查询'); return; }
  const rows = [resultColumns.value.map((c) => c.title), ...resultData.value.map((r) => resultColumns.value.map((c) => r[c.dataIndex]))];
  const csv = rows.map((r) => r.join(',')).join('\n');
  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a'); a.href = url; a.download = `analytics_${Date.now()}.csv`; a.click();
  URL.revokeObjectURL(url);
  message.success('Excel 导出完成');
}
runQuery();
</script>

<style lang="scss" scoped>
.toolbar { display: flex; gap: 16px; margin-bottom: 16px; align-items: center; }
.sql-builder { background: #f6ffed; border: 1px solid #b7eb8f; border-radius: 6px; padding: 16px; font-family: monospace; }
.sql-line { display: flex; gap: 8px; margin-bottom: 8px; align-items: center; flex-wrap: wrap; }
.sql-kw { color: #fa541c; font-weight: 700; min-width: 60px; }
.summary-label { font-weight: 700; text-align: right; }
</style>
