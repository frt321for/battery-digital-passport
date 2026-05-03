<template>
  <n-layout has-sider style="height: 100vh">
    <n-layout-sider
      bordered
      :collapsed="appStore.sidebarCollapsed"
      collapse-mode="width"
      :collapsed-width="64"
      :width="220"
      show-trigger
      @collapse="appStore.setSidebarCollapsed(true)"
      @expand="appStore.setSidebarCollapsed(false)"
    >
      <div class="logo">
        <n-icon size="28" color="#2080F0">
          <BatteryCharging />
        </n-icon>
        <span v-show="!appStore.sidebarCollapsed" class="logo-text">电池护照</span>
      </div>
      <n-menu
        :collapsed="appStore.sidebarCollapsed"
        :collapsed-width="64"
        :collapsed-icon-size="22"
        :options="menuOptions"
        :value="activeKey"
        @update:value="handleMenuClick"
      />
    </n-layout-sider>
    <n-layout>
      <n-layout-header bordered style="height: 56px; display: flex; align-items: center; justify-content: space-between; padding: 0 24px;">
        <n-breadcrumb>
          <n-breadcrumb-item v-for="item in breadcrumbs" :key="item.name">
            {{ item.label }}
          </n-breadcrumb-item>
        </n-breadcrumb>
        <n-space align="center" :size="12">
          <n-tag :type="roleTagType" size="small">{{ roleLabel }}</n-tag>
          <span style="font-size: 13px; color: #666;">{{ userDisplayName }}</span>
          <n-button text size="small" @click="handleLogout">退出</n-button>
        </n-space>
      </n-layout-header>
      <n-layout-content content-style="padding: 24px;" :native-scrollbar="false">
        <router-view />
      </n-layout-content>
    </n-layout>
  </n-layout>
</template>

<script setup lang="ts">
import { computed, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NIcon, NMenu, NLayout, NLayoutSider, NLayoutHeader, NLayoutContent, NBreadcrumb, NBreadcrumbItem, NSpace, NTag, NButton } from 'naive-ui'
import type { MenuOption } from 'naive-ui'
import {
  BatteryChargingOutline as BatteryCharging,
  GridOutline as Dashboard,
  ListOutline as List,
  FolderOutline as Batch,
  ShieldCheckmarkOutline as Scoring,
  DocumentTextOutline as WorkOrder,
  SparklesOutline as AiReport,
  ClipboardOutline as Inspection,
  DownloadOutline as Export,
  CloudUploadOutline as BatchImport,
  QrCodeOutline as QrCode,
} from '@vicons/ionicons5'
import { useAppStore } from '@/stores/app'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()

const roleMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  ADMIN: { label: '管理员', type: 'error' },
  SUPERVISOR: { label: '运营主管', type: 'warning' },
  OPERATOR: { label: '操作员', type: 'info' },
  INSPECTOR: { label: '质检员', type: 'success' },
  TECHNICIAN: { label: '维修人员', type: 'default' },
  SALES: { label: '销售交付', type: 'info' },
  AUDITOR: { label: '审计', type: 'default' },
}

const currentUser = computed(() => {
  try { return JSON.parse(localStorage.getItem('user') || '{}') } catch { return {} }
})
const userDisplayName = computed(() => currentUser.value.displayName || currentUser.value.username || '未登录')
const roleLabel = computed(() => roleMap[currentUser.value.role]?.label || currentUser.value.role || '')
const roleTagType = computed(() => roleMap[currentUser.value.role]?.type || 'default')

function handleLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}

const activeKey = computed(() => {
  if (route.name === 'Dashboard') return 'dashboard'
  if (route.path.startsWith('/batteries')) return 'batteries'
  if (route.path.startsWith('/batches')) return 'batches'
  if (route.path.startsWith('/scoring-rules')) return 'scoring-rules'
  if (route.path.startsWith('/workorders')) return 'workorders'
  if (route.path.startsWith('/ai-report')) return 'ai-report'
  if (route.path.startsWith('/batch-import')) return 'batch-import'
  if (route.path.startsWith('/qr-bind')) return 'qr-bind'
  if (route.path.startsWith('/inspection')) return 'inspection'
  if (route.path.startsWith('/passport-export')) return 'passport-export'
  return ''
})

const breadcrumbs = computed(() => {
  const items = [{ name: 'home', label: '首页' }]
  if (route.name === 'Dashboard') items.push({ name: 'dashboard', label: '总览看板' })
  if (route.name === 'BatteryList') items.push({ name: 'batteries', label: '电池包列表' })
  if (route.name === 'BatteryDetail') items.push({ name: 'batteries', label: '电池包列表' }, { name: 'detail', label: '电池包详情' })
  if (route.name === 'BatchList') items.push({ name: 'batches', label: '批次管理' })
  if (route.name === 'BatchDetail') items.push({ name: 'batches', label: '批次管理' }, { name: 'detail', label: '批次详情' })
  if (route.name === 'ScoringRules') items.push({ name: 'scoring-rules', label: '评分规则' })
  if (route.name === 'WorkOrderList') items.push({ name: 'workorders', label: '工单工作台' })
  if (route.name === 'WorkOrderDetail') items.push({ name: 'workorders', label: '工单工作台' }, { name: 'detail', label: '工单详情' })
  if (route.name === 'BatchImport') items.push({ name: 'batch-import', label: '批量导入' })
  if (route.name === 'QrCodeBind') items.push({ name: 'qr-bind', label: 'QR码绑定' })
  if (route.name === 'AiReport') items.push({ name: 'ai-report', label: 'AI 报告' })
  if (route.name === 'InspectionEntry') items.push({ name: 'inspection', label: '检测录入' })
  if (route.name === 'PassportExport') items.push({ name: 'passport-export', label: '护照导出' })
  return items
})

function renderIcon(icon: any) {
  return () => h(NIcon, null, { default: () => h(icon) })
}

const menuOptions: MenuOption[] = [
  { label: '总览看板', key: 'dashboard', icon: renderIcon(Dashboard) },
  { label: '电池包列表', key: 'batteries', icon: renderIcon(List) },
  { label: '批次管理', key: 'batches', icon: renderIcon(Batch) },
  { label: '批量导入', key: 'batch-import', icon: renderIcon(BatchImport) },
  { label: 'QR码绑定', key: 'qr-bind', icon: renderIcon(QrCode) },
  { label: '评分规则', key: 'scoring-rules', icon: renderIcon(Scoring) },
  { label: '工单工作台', key: 'workorders', icon: renderIcon(WorkOrder) },
  { label: 'AI 报告', key: 'ai-report', icon: renderIcon(AiReport) },
  { label: '检测录入', key: 'inspection', icon: renderIcon(Inspection) },
  { label: '护照导出', key: 'passport-export', icon: renderIcon(Export) },
]

function handleMenuClick(key: string) {
  const routes: Record<string, string> = {
    dashboard: '/',
    batteries: '/batteries',
    batches: '/batches',
    'scoring-rules': '/scoring-rules',
    workorders: '/workorders',
    'ai-report': '/ai-report',
    'batch-import': '/batch-import',
    'qr-bind': '/qr-bind',
    inspection: '/inspection',
    'passport-export': '/passport-export',
  }
  router.push(routes[key] || '/')
}
</script>

<style scoped lang="scss">
.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid rgb(239, 239, 245);

  .logo-text {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    white-space: nowrap;
  }
}
</style>
