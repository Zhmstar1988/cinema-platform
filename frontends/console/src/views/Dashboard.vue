<template>
  <div class="dashboard">
    <a-row :gutter="16">
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="kpi-card" style="border-left:4px solid #1890ff">
          <div class="kpi-label">今日票房</div>
          <div class="kpi-value">¥{{ kpi.todayGMV.toLocaleString() }}</div>
          <div class="kpi-change up">↑ 12.5% vs 昨日</div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="kpi-card" style="border-left:4px solid #52c41a">
          <div class="kpi-label">本周票房</div>
          <div class="kpi-value">¥{{ kpi.weekGMV.toLocaleString() }}</div>
          <div class="kpi-change up">↑ 8.3% vs 上周</div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="kpi-card" style="border-left:4px solid #fa8c16">
          <div class="kpi-label">今日场次</div>
          <div class="kpi-value">{{ kpi.screeningsCount }}</div>
          <div class="kpi-change">· 运行中</div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="kpi-card" style="border-left:4px solid #eb2f96">
          <div class="kpi-label">上座率</div>
          <div class="kpi-value">{{ kpi.occupancyRate }}%</div>
          <div class="kpi-change down">↓ 2.1% vs 昨日</div>
        </div>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-top:16px">
      <a-col :xs="24" :lg="16">
        <div class="panel"><h3>近7日票房走势（实时 SSE）</h3><div ref="gmvChartRef" style="height:320px"></div></div>
      </a-col>
      <a-col :xs="24" :lg="8">
        <div class="panel" style="height:100%">
          <h3>实时订单</h3>
          <div class="live-order-num">{{ liveOrderCount }}</div>
          <p class="live-desc">今日已出票数 · 每 5 秒更新</p>
          <a-progress :percent="liveOrderPercent" :stroke-color="'#1890ff'" />
        </div>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-top:16px">
      <a-col :xs="24" :lg="12">
        <div class="panel"><h3>本周 TOP 10 电影</h3><div ref="pieChartRef" style="height:360px"></div></div>
      </a-col>
      <a-col :xs="24" :lg="12">
        <div class="panel"><h3>各影院票房</h3><div ref="barChartRef" style="height:360px"></div></div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue';
import * as echarts from 'echarts';

const kpi = reactive({ todayGMV: 128540, weekGMV: 892340, screeningsCount: 48, occupancyRate: 78.5 });
const liveOrderCount = ref(342);
const liveOrderPercent = ref(68);
const gmvChartRef = ref<HTMLElement | null>(null);
const pieChartRef = ref<HTMLElement | null>(null);
const barChartRef = ref<HTMLElement | null>(null);
let gmvChart: echarts.ECharts | null = null;
let pieChart: echarts.ECharts | null = null;
let barChart: echarts.ECharts | null = null;
let liveTimer: number | null = null;

function initCharts() {
  if (!gmvChartRef.value || !pieChartRef.value || !barChartRef.value) return;
  gmvChart = echarts.init(gmvChartRef.value);
  pieChart = echarts.init(pieChartRef.value);
  barChart = echarts.init(barChartRef.value);
  const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
  gmvChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: days },
    yAxis: { type: 'value', name: '¥' },
    series: [{ name: '票房', type: 'line', smooth: true,
      data: [85000, 92000, 110000, 98000, 125000, 168000, 145000],
      areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(24,144,255,0.4)'},{offset:1,color:'rgba(24,144,255,0.05)'}]) },
      lineStyle: { color: '#1890ff', width: 3 }, itemStyle: { color: '#1890ff' },
    }],
  });
  pieChart.setOption({
    tooltip: { trigger: 'item' }, legend: { bottom: 0 },
    series: [{ type: 'pie', radius: ['40%','70%'], itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      data: [
        { value: 185000, name: '星际远征 3' }, { value: 142000, name: '深夜食堂' },
        { value: 128000, name: '萌宠大冒险' }, { value: 115000, name: '速度与激情 12' },
        { value: 98000, name: '迷雾之城' }, { value: 87000, name: '山海传说' },
        { value: 75000, name: '暗夜骑士' }, { value: 62000, name: '星河彼岸' },
        { value: 54000, name: '城南旧事' }, { value: 48000, name: '冬日暖阳' },
      ],
    }],
  });
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['总店','城东店','万达店','城西店'] },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: [425000,318000,289000,256000], itemStyle: { color: '#52c41a', borderRadius: [4,4,0,0] } }],
  });
}

onMounted(async () => {
  await nextTick();
  initCharts();
  liveTimer = window.setInterval(() => {
    liveOrderCount.value += Math.floor(Math.random() * 5) + 1;
    liveOrderPercent.value = Math.min(100, Math.floor((liveOrderCount.value / 500) * 100));
    kpi.todayGMV += Math.floor(Math.random() * 1000);
  }, 5000);
});
onUnmounted(() => {
  if (liveTimer) clearInterval(liveTimer);
  gmvChart?.dispose(); pieChart?.dispose(); barChart?.dispose();
});
</script>

<style lang="scss" scoped>
.kpi-card { background: #fff; padding: 20px 24px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.kpi-label { color: #8c8c8c; font-size: 14px; }
.kpi-value { font-size: 28px; font-weight: 700; color: #262626; margin: 8px 0 4px; }
.kpi-change { font-size: 12px; color: #8c8c8c; &.up { color: #52c41a; } &.down { color: #ff4d4f; } }
.panel { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.panel h3 { margin: 0 0 16px; font-size: 16px; }
.live-order-num { font-size: 56px; font-weight: 800; color: #1890ff; text-align: center; margin: 16px 0 8px; }
.live-desc { text-align: center; color: #8c8c8c; margin-bottom: 20px; }
</style>
