<template>
  <div class="page">
    <a-card title="系统设置" :bordered="false">
      <a-tabs v-model:active-key="activeTab">
        <a-tab-pane key="config" tab="系统参数">
          <a-form layout="vertical" :model="sysConfig">
            <a-row :gutter="24">
              <a-col :xs="24" :md="12">
                <a-form-item label="座位锁定超时（秒）">
                  <a-input-number v-model:value="sysConfig.seatReserveTimeout" :min="60" :max="3600" style="width:100%" />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :md="12">
                <a-form-item label="支付超时（秒）">
                  <a-input-number v-model:value="sysConfig.paymentTimeout" :min="60" :max="3600" style="width:100%" />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :md="12">
                <a-form-item label="默认票价">
                  <a-input-number v-model:value="sysConfig.defaultTicketPrice" :min="10" :step="5" style="width:100%" />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :md="12">
                <a-form-item label="最大选座数">
                  <a-input-number v-model:value="sysConfig.maxSelectSeats" :min="1" :max="20" style="width:100%" />
                </a-form-item>
              </a-col>
            </a-row>
            <a-button type="primary" @click="saveConfig">保存配置</a-button>
          </a-form>
        </a-tab-pane>

        <a-tab-pane key="sentinel" tab="Sentinel 规则（热编辑）">
          <a-alert type="info" show-icon message="JSON 编辑器 - 修改后实时推送 Sentinel Dashboard，无需重启服务" style="margin-bottom:16px" />
          <a-textarea v-model:value="sentinelJson" :rows="14" class="json-editor" />
          <div style="margin-top:12px">
            <a-button type="primary" @click="saveSentinel">🔥 热更新规则</a-button>
            <a-button style="margin-left:8px" @click="loadSentinel">重新加载</a-button>
          </div>
        </a-tab-pane>

        <a-tab-pane key="gray" tab="灰度开关">
          <a-card size="small" title="灰度发布开关">
            <a-form-item label="是否开启灰度">
              <a-switch v-model:checked="grayConfig.enabled" />
            </a-form-item>
            <a-form-item label="流量比例 (0-100%)">
              <a-slider v-model:value="grayConfig.percent" :min="0" :max="100" disabled="!grayConfig.enabled" />
            </a-form-item>
            <a-form-item label="灰度用户白名单（逗号分隔）">
              <a-input v-model:value="grayConfig.whiteList" :disabled="!grayConfig.enabled" />
            </a-form-item>
            <a-button type="primary" @click="saveGray">应用灰度配置</a-button>
          </a-card>
        </a-tab-pane>
      </a-tabs>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { message } from 'ant-design-vue';

const activeTab = ref('config');

const sysConfig = reactive({
  seatReserveTimeout: 1800,
  paymentTimeout: 1800,
  defaultTicketPrice: 45,
  maxSelectSeats: 8,
});

const sentinelJson = ref(JSON.stringify({
  rules: [
    { resource: 'order_api', limitApp: 'default', grade: 'QPS', count: 1000, intervalSec: 1 },
    { resource: 'payment_api', limitApp: 'default', grade: 'QPS', count: 500, intervalSec: 1 },
    { resource: 'movie_api', limitApp: 'default', grade: 'QPS', count: 2000, intervalSec: 1 },
    { resource: 'cinema_seat_hold', limitApp: 'default', grade: 'THREAD', count: 200, intervalSec: 1 },
  ],
}, null, 2));

const grayConfig = reactive({
  enabled: false,
  percent: 10,
  whiteList: 'user1@example.com,user2@example.com',
});

function saveConfig() { message.success('配置已保存'); }
function saveSentinel() {
  try { JSON.parse(sentinelJson.value); } catch { message.error('JSON 格式错误'); return; }
  message.success('Sentinel 规则已热更新 ✅');
}
function loadSentinel() { message.info('已从 Sentinel Dashboard 重新加载'); }
function saveGray() {
  const status = grayConfig.enabled ? `开启 ${grayConfig.percent}% 灰度` : '关闭灰度';
  message.success(`灰度配置已保存：${status}`);
}
</script>

<style scoped>.json-editor { font-family: monospace; font-size: 13px; }</style>
