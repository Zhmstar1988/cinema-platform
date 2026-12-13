<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <span class="logo-icon">🎬</span>
        <h1>欢迎回来</h1>
        <p>登录小徐影城，开启观影之旅</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="邮箱" prefix-icon="Message" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="密码"
            prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <div class="form-row">
            <el-checkbox v-model="form.remember">记住我</el-checkbox>
            <a class="register-link" href="#">注册账号</a>
          </div>
        </el-form-item>
        <el-button
          type="primary"
          :loading="loading"
          :disabled="lockLocked"
          class="login-btn"
          @click="handleLogin"
        >
          {{ lockLocked ? `账号锁定中 ${lockCountdownStr}` : '登录' }}
        </el-button>
        <p v-if="!lockLocked && authStore.lockInfo.failCount > 0" class="lock-hint">
          登录失败 {{ authStore.lockInfo.failCount }} / 5 次
        </p>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();
const router = useRouter();
const route = useRoute();

const formRef = ref<FormInstance>();
const loading = ref(false);

const form = reactive({ email: '', password: '', remember: false });
const rules: FormRules = {
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }, { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
};

const lockLocked = computed(() => {
  if (!authStore.lockInfo.locked) return false;
  if (Date.now() >= authStore.lockInfo.until) return false;
  return true;
});

const lockRemaining = ref(0);
let t: number | null = null;
const lockCountdownStr = computed(() => {
  const secs = Math.ceil(lockRemaining.value / 1000);
  const m = Math.floor(secs / 60).toString().padStart(2, '0');
  const s = (secs % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
});

onMounted(() => {
  if (authStore.lockInfo.locked) {
    lockRemaining.value = Math.max(0, authStore.lockInfo.until - Date.now());
    t = window.setInterval(() => {
      lockRemaining.value = Math.max(0, authStore.lockInfo.until - Date.now());
      if (lockRemaining.value === 0 && t) { clearInterval(t); authStore.lockInfo.locked = false; authStore.lockInfo.failCount = 0; }
    }, 1000);
  }
});
onUnmounted(() => { if (t) clearInterval(t); });

async function handleLogin() {
  await formRef.value?.validate();
  loading.value = true;
  try {
    await authStore.login(form.email, form.password);
    ElMessage.success('登录成功');
    const redirect = (route.query.redirect as string) || '/';
    router.push(redirect);
  } catch (e: any) {
    ElMessage.error(e?.message || '登录失败');
  } finally { loading.value = false; }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 80vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 50%, #909399 100%);
}
.login-card {
  width: 420px; background: #fff; border-radius: 16px; padding: 40px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
.login-header { text-align: center; margin-bottom: 28px; }
.login-header .logo-icon { font-size: 48px; }
.login-header h1 { margin: 12px 0 4px; font-size: 24px; }
.login-header p { margin: 0; color: #909399; font-size: 14px; }
.form-row { display: flex; justify-content: space-between; align-items: center; width: 100%; }
.register-link { color: #409eff; text-decoration: none; font-size: 14px; }
.login-btn { width: 100%; height: 44px; font-size: 16px; }
.lock-hint { text-align: center; margin: 12px 0 0; font-size: 13px; color: #e6a23c; }
</style>
