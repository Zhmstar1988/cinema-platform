<template>
  <el-config-provider :locale="zhCn">
    <div class="app-root">
      <header class="top-nav">
        <div class="nav-inner">
          <router-link to="/" class="nav-logo">
            <span class="logo-icon">🎬</span>
            <span class="logo-text">小徐影城</span>
          </router-link>
          <nav class="nav-links">
            <router-link to="/" class="nav-link" active-class="active">首页</router-link>
            <router-link to="/movies" class="nav-link" active-class="active">热门电影</router-link>
            <router-link to="/movies" class="nav-link" active-class="active">排片</router-link>
          </nav>
          <div class="nav-right">
            <template v-if="authStore.isLoggedIn">
              <router-link to="/orders" class="nav-link">我的订单</router-link>
              <router-link to="/tickets" class="nav-link">我的票</router-link>
              <el-dropdown @command="handleDropdown">
                <span class="user-dropdown">
                  <el-avatar :size="32" style="background:#409eff">{{ authStore.user?.nickname?.[0] || 'U' }}</el-avatar>
                  <span class="user-name">{{ authStore.user?.nickname || authStore.user?.email }}</span>
                  <el-icon><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <router-link to="/login" class="nav-login-btn">登录 / 注册</router-link>
            </template>
          </div>
        </div>
      </header>

      <main class="app-main">
        <router-view v-slot="{ Component, route }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </main>

      <footer class="app-footer">
        <p>© 2026 小徐影城 · Cinema Platform · Powered by Spring Boot + Vue 3</p>
      </footer>
    </div>
  </el-config-provider>
</template>

<script setup lang="ts">
import { onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import zhCn from 'element-plus/es/locale/lang/zh-cn';
import NProgress from 'nprogress';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();

NProgress.configure({ showSpinner: false });

watch(() => route.path, () => {
  NProgress.start();
}, { flush: 'post' });

onMounted(() => {
  NProgress.done();
});

router.afterEach(() => {
  NProgress.done();
});

const handleDropdown = (cmd: string) => {
  if (cmd === 'logout') {
    authStore.logout();
    router.push('/');
  } else if (cmd === 'profile') {
    router.push('/user');
  }
};
</script>

<style lang="scss">
.fade-enter-active, .fade-leave-active { transition: opacity 0.25s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "PingFang SC", "Microsoft YaHei", sans-serif;
  background: #f5f7fa;
  color: #303133;
}

* { box-sizing: border-box; }

.app-root { min-height: 100vh; display: flex; flex-direction: column; }

.top-nav {
  position: sticky; top: 0; z-index: 100;
  background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  height: 64px;
}
.nav-inner {
  max-width: 1280px; margin: 0 auto; height: 100%;
  display: flex; align-items: center; padding: 0 24px; gap: 32px;
}
.nav-logo {
  display: flex; align-items: center; gap: 8px;
  text-decoration: none; font-size: 20px; font-weight: 700; color: #409eff;
}
.logo-icon { font-size: 24px; }
.nav-links { display: flex; gap: 24px; }
.nav-link {
  text-decoration: none; color: #606266; font-size: 15px; font-weight: 500;
  padding: 4px 0; transition: color 0.2s;
  &:hover { color: #409eff; }
  &.active { color: #409eff; border-bottom: 2px solid #409eff; }
}
.nav-right { margin-left: auto; display: flex; align-items: center; gap: 16px; }
.user-dropdown {
  display: flex; align-items: center; gap: 8px; cursor: pointer;
  padding: 4px 12px; border-radius: 20px; transition: background 0.2s;
  &:hover { background: #f0f2f5; }
}
.user-name { font-size: 14px; color: #303133; }
.nav-login-btn {
  padding: 6px 20px; background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff !important; border-radius: 20px; text-decoration: none; font-size: 14px;
  &:hover { opacity: 0.9; }
}

.app-main { flex: 1; max-width: 1280px; width: 100%; margin: 0 auto; padding: 24px; }
.app-footer {
  text-align: center; padding: 24px; color: #909399; font-size: 13px;
  border-top: 1px solid #e4e7ed; background: #fff;
}
</style>
