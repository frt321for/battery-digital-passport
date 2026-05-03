<template>
  <div class="login-page">
    <div class="login-bg"></div>
    <div class="login-container">
      <n-card class="login-card" :bordered="false">
        <div class="login-header">
          <div class="login-icon">
            <svg viewBox="0 0 24 24" width="36" height="36" fill="none" stroke="currentColor" stroke-width="1.5">
              <rect x="6" y="3" width="12" height="18" rx="2" />
              <line x1="10" y1="3" x2="10" y2="1" />
              <line x1="14" y1="3" x2="14" y2="1" />
              <rect x="9" y="7" width="6" height="4" rx="1" fill="currentColor" opacity="0.3" />
              <line x1="9" y1="14" x2="15" y2="14" opacity="0.5" />
              <line x1="9" y1="16.5" x2="13" y2="16.5" opacity="0.3" />
            </svg>
          </div>
          <h1 class="login-title">退役电池数字护照平台</h1>
          <p class="login-subtitle">Battery Digital Passport & Refurbishment Platform</p>
        </div>

        <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" class="login-form">
          <n-form-item path="username">
            <n-input
              v-model:value="form.username"
              placeholder="用户名"
              size="large"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <n-icon :size="18"><PersonOutline /></n-icon>
              </template>
            </n-input>
          </n-form-item>
          <n-form-item path="password">
            <n-input
              v-model:value="form.password"
              type="password"
              placeholder="密码"
              size="large"
              show-password-on="click"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <n-icon :size="18"><LockClosedOutline /></n-icon>
              </template>
            </n-input>
          </n-form-item>
        </n-form>

        <n-button
          type="primary"
          block
          size="large"
          :loading="loading"
          @click="handleLogin"
          class="login-btn"
        >
          登 录
        </n-button>

        <div class="login-footer">
          <n-divider />
          <div class="demo-accounts">
            <span class="demo-label">演示账号</span>
            <div class="account-chips">
              <n-tag
                v-for="acc in demoAccounts"
                :key="acc.user"
                size="small"
                :type="acc.user === activeDemo ? 'info' : 'default'"
                class="account-chip"
                @click="fillDemo(acc)"
              >
                {{ acc.label }}
              </n-tag>
            </div>
          </div>
        </div>
      </n-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NForm, NFormItem, NInput, NButton, NIcon, NTag, NDivider, useMessage } from 'naive-ui'
import type { FormInst, FormRules } from 'naive-ui'
import { PersonOutline, LockClosedOutline } from '@vicons/ionicons5'
import request from '@/api/request'

const router = useRouter()
const message = useMessage()
const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const activeDemo = ref('')

const form = reactive({ username: '', password: '' })

const rules: FormRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
}

// WARNING: 以下为开发环境演示账号，生产环境部署前必须移除此数组及相关UI逻辑
const demoAccounts = [
  { user: 'admin', pass: 'admin123', label: '管理员' },
  { user: 'operator', pass: 'operator123', label: '操作员' },
  { user: 'inspector', pass: 'inspector123', label: '质检员' },
  { user: 'supervisor', pass: 'super123', label: '运营主管' },
  { user: 'technician', pass: 'tech123', label: '维修' },
  { user: 'sales', pass: 'sales123', label: '销售' },
  { user: 'auditor', pass: 'audit123', label: '审计' },
]

function fillDemo(acc: { user: string; pass: string }) {
  form.username = acc.user
  form.password = acc.pass
  activeDemo.value = acc.user
}

async function handleLogin() {
  try { await formRef.value?.validate() } catch { return }

  loading.value = true
  try {
    const res = await request.post('/auth/login', form)
    const data = (res as any).data
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify({
      username: data.username,
      displayName: data.displayName,
      role: data.role,
    }))
    message.success(`欢迎回来，${data.displayName || data.username}`)
    router.push('/')
  } catch (e: any) {
    message.error(e?.response?.data?.error || e?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  background: #0a0a1a;
  background-image:
    radial-gradient(ellipse 80% 50% at 50% -20%, rgba(59, 130, 246, 0.15), transparent),
    radial-gradient(ellipse 60% 40% at 80% 100%, rgba(16, 185, 129, 0.08), transparent);
}

.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  padding: 24px;
}

.login-card {
  width: 400px;
  background: rgba(18, 18, 36, 0.85) !important;
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.06) !important;
  border-radius: 16px !important;
  padding: 8px;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.5), 0 0 0 1px rgba(255, 255, 255, 0.03);
}

:deep(.n-card__content) {
  padding: 32px 28px 24px !important;
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.2), rgba(16, 185, 129, 0.15));
  border: 1px solid rgba(59, 130, 246, 0.2);
  color: #60a5fa;
  margin-bottom: 16px;
}

.login-title {
  font-size: 20px;
  font-weight: 600;
  color: #e2e8f0;
  margin: 0 0 6px;
  letter-spacing: 0.5px;
}

.login-subtitle {
  font-size: 12px;
  color: rgba(148, 163, 184, 0.6);
  margin: 0;
  letter-spacing: 0.3px;
}

.login-form {
  margin-bottom: 8px;
}

:deep(.n-input) {
  background: rgba(255, 255, 255, 0.04) !important;
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
  border-radius: 10px !important;
}

:deep(.n-input:hover),
:deep(.n-input--focus) {
  border-color: rgba(59, 130, 246, 0.4) !important;
}

:deep(.n-input__prefix) {
  color: rgba(148, 163, 184, 0.5);
  margin-right: 8px;
}

:deep(.n-input .n-input__input-el),
:deep(.n-input .n-input__textarea-el) {
  color: #e2e8f0 !important;
}

:deep(.n-input::placeholder) {
  color: rgba(148, 163, 184, 0.4) !important;
}

.login-btn {
  margin-top: 8px;
  height: 44px !important;
  border-radius: 10px !important;
  font-size: 15px !important;
  font-weight: 500 !important;
  background: linear-gradient(135deg, #3b82f6, #2563eb) !important;
  border: none !important;
  letter-spacing: 2px;
}

.login-btn:hover {
  background: linear-gradient(135deg, #60a5fa, #3b82f6) !important;
}

.login-footer {
  margin-top: 16px;
}

:deep(.n-divider) {
  margin: 12px 0 16px !important;
  border-color: rgba(255, 255, 255, 0.06) !important;
}

.demo-accounts {
  text-align: center;
}

.demo-label {
  display: block;
  font-size: 11px;
  color: rgba(148, 163, 184, 0.4);
  margin-bottom: 10px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.account-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  justify-content: center;
}

.account-chip {
  cursor: pointer;
  transition: all 0.15s;
  font-size: 12px !important;
}

.account-chip:hover {
  transform: translateY(-1px);
}
</style>
