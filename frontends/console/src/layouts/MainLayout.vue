<template>
  <a-layout style="min-height: 100vh">
    <a-layout-sider v-model:collapsed="store.collapsed" :collapsible="true" theme="dark" width="220">
      <div class="logo">
        <span v-if="!store.collapsed">🎬 小徐影城</span>
        <span v-else>🎬</span>
      </div>
      <a-menu theme="dark" mode="inline" :selected-keys="selectedKeys" @click="onMenuClick">
        <a-menu-item key="/dashboard"><DashboardOutlined /><span>运营看板</span></a-menu-item>
        <a-menu-item key="/cinemas"><ShopOutlined /><span>影院管理</span></a-menu-item>
        <a-menu-item key="/halls"><AuditoriumOutlined /><span>影厅管理</span></a-menu-item>
        <a-menu-item key="/movies"><VideoCameraOutlined /><span>电影管理</span></a-menu-item>
        <a-menu-item key="/screenings"><CalendarOutlined /><span>排片管理</span></a-menu-item>
        <a-menu-item key="/seats"><TeamOutlined /><span>座位管理</span></a-menu-item>
        <a-menu-item key="/orders"><FileTextOutlined /><span>订单管理</span></a-menu-item>
        <a-menu-item key="/refunds"><UndoOutlined /><span>退款审核</span></a-menu-item>
        <a-menu-item key="/analytics"><BarChartOutlined /><span>数据分析</span></a-menu-item>
        <a-menu-item key="/settings"><SettingOutlined /><span>系统设置</span></a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background:#fff;padding:0 24px;display:flex;justify-content:flex-end;align-items:center;box-shadow:0 1px 4px rgba(0,0,0,0.08)">
        <a-dropdown>
          <span style="display:flex;align-items:center;gap:8px;cursor:pointer">
            <a-avatar style="background:#1890ff">A</a-avatar>
            {{ store.user?.name || '管理员' }}
            <DownOutlined />
          </span>
          <template #overlay>
            <a-menu>
              <a-menu-item key="logout" @click="handleLogout">退出登录</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </a-layout-header>
      <a-layout-content style="margin:16px;padding:24px;background:#f0f2f5;border-radius:8px">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import {
  DashboardOutlined, ShopOutlined, AuditoriumOutlined, VideoCameraOutlined,
  CalendarOutlined, TeamOutlined, FileTextOutlined, UndoOutlined,
  BarChartOutlined, SettingOutlined, DownOutlined,
} from '@ant-design/icons-vue';
import { useConsoleStore } from '@/stores/console';

const router = useRouter();
const route = useRoute();
const store = useConsoleStore();
const selectedKeys = computed(() => [route.path]);

function onMenuClick({ key }: { key: string }) { router.push(key); }
function handleLogout() { store.logout(); router.push('/login'); }
onMounted(() => store.initFromStorage());
</script>

<style lang="scss" scoped>
.logo { height: 48px; line-height: 48px; text-align: center; color: #fff; font-size: 16px; font-weight: 700; background: rgba(255,255,255,0.08); margin: 0; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
