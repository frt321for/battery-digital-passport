<template>
  <div>
    <n-page-header title="电池包详情" @back="router.back()" />

    <n-grid :cols="3" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="基本信息">
          <n-descriptions :column="1" label-placement="left" bordered size="small">
            <n-descriptions-item label="编号">{{ battery?.code }}</n-descriptions-item>
            <n-descriptions-item label="型号">{{ battery?.model || '-' }}</n-descriptions-item>
            <n-descriptions-item label="批次">
              <a v-if="battery?.batchId" style="color:#2080f0;cursor:pointer;" @click="router.push(`/batches/${battery.batchId}`)">{{ battery.batchName }}</a>
              <span v-else>-</span>
            </n-descriptions-item>
            <n-descriptions-item label="来源">{{ battery?.source || '-' }}</n-descriptions-item>
            <n-descriptions-item label="额定容量">{{ battery?.ratedCapacityAh ? `${battery.ratedCapacityAh} Ah` : '-' }}</n-descriptions-item>
            <n-descriptions-item label="外观状态">{{ battery?.appearance || '-' }}</n-descriptions-item>
            <n-descriptions-item label="状态">
              <n-tag :type="statusType" size="small">{{ statusLabel }}</n-tag>
            </n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
      <n-gi :span="2">
        <n-card title="数字护照">
          <template #header-extra>
            <n-tag v-if="passport" :type="passport.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              v{{ passport.version }} · {{ passport.status === 'DRAFT' ? '草稿' : passport.status === 'ACTIVE' ? '生效' : '归档' }}
            </n-tag>
          </template>
          <n-descriptions :column="2" label-placement="left" bordered size="small">
            <n-descriptions-item label="护照编号">{{ passport?.passportNo || '-' }}</n-descriptions-item>
            <n-descriptions-item label="版本">v{{ passport?.version || 1 }}</n-descriptions-item>
            <n-descriptions-item label="外部编号">{{ passport?.externalRef || '未设置' }}</n-descriptions-item>
            <n-descriptions-item label="创建时间">{{ passport?.createdAt || '-' }}</n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="遥测数据" style="margin-top: 16px;">
      <template #header-extra>
        <n-space>
          <n-button size="small" @click="loadTelemetry">刷新</n-button>
          <n-button size="small" @click="checkQuality">数据质量检查</n-button>
        </n-space>
      </template>
      <div v-if="telemetry.length > 0" style="height: 300px;">
        <v-chart :option="chartOption" autoresize />
      </div>
      <n-empty v-else description="暂无遥测数据" />
    </n-card>

    <n-card v-if="qualityIssues.length > 0" title="数据质量问题" style="margin-top: 16px;">
      <n-alert v-for="issue in qualityIssues" :key="issue.eventId" :type="issue.type.includes('ABNORMAL') ? 'error' : 'warning'" style="margin-bottom: 8px;">
        [{{ issue.type }}] {{ issue.description }}
      </n-alert>
    </n-card>

    <n-card title="评分历史" style="margin-top: 16px;" v-if="scoringHistory.length > 0">
      <n-data-table :columns="scoringColumns" :data="scoringHistory" :bordered="false" size="small" />
    </n-card>

    <n-card title="生命周期事件" style="margin-top: 16px;">
      <n-timeline v-if="events.length > 0">
        <n-timeline-item v-for="event in events" :key="event.id"
          :type="event.eventType.includes('REGISTERED') || event.eventType.includes('ADMITTED') ? 'success' : 'info'"
          :title="formatEventType(event.eventType)"
          :content="event.payload"
          :time="event.createdAt" />
      </n-timeline>
      <n-empty v-else description="暂无事件记录" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NDescriptions, NDescriptionsItem, NTag, NTimeline, NTimelineItem, NEmpty, NButton, NSpace, NAlert, NDataTable } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent])
import { batteryApi, passportApi, auditApi, type BatteryPack, type Passport, type LifecycleEvent } from '@/api/battery'
import request from '@/api/request'

const router = useRouter()
const route = useRoute()
const battery = ref<BatteryPack | null>(null)
const passport = ref<Passport | null>(null)
const events = ref<LifecycleEvent[]>([])
const telemetry = ref<any[]>([])
const qualityIssues = ref<any[]>([])
const scoringHistory = ref<any[]>([])

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  ADMITTED: { label: '已入库', type: 'info' },
  PENDING_INSPECTION: { label: '待检测', type: 'warning' },
  PENDING_SCORING: { label: '待评分', type: 'warning' },
  PENDING_REPAIR: { label: '待返修', type: 'error' },
  SHIPPED: { label: '已出库', type: 'success' },
  INSPECTED: { label: '已检测', type: 'info' },
  PENDING_SHIPMENT: { label: '待出库', type: 'warning' },
  PENDING_SEAL: { label: '待封存', type: 'warning' },
  SEALED: { label: '已封存', type: 'default' },
  IN_PROCESS: { label: '处理中', type: 'info' },
  SCRAPPED: { label: '已报废', type: 'default' },
  FROZEN: { label: '已冻结', type: 'error' },
}

const statusLabel = computed(() => battery.value ? (statusMap[battery.value.status]?.label || battery.value.status) : '')
const statusType = computed(() => battery.value ? (statusMap[battery.value.status]?.type || 'default') : 'default')

const scoringColumns: DataTableColumns<any> = [
  { title: '结论', key: 'conclusion', width: 100 },
  { title: '风险等级', key: 'riskLevel', width: 100 },
  {
    title: '命中规则', key: 'hitRules', width: 150,
    render(row) { return row.hitRules || '无' },
  },
  {
    title: '人工覆盖', key: 'overridden', width: 100,
    render(row) { return row.overridden ? h(NTag, { type: 'warning', size: 'small' }, { default: () => '已覆盖' }) : '-' },
  },
  { title: '时间', key: 'createdAt', width: 180 },
]

const chartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['电压 (V)', '温度 (°C)'] },
  grid: { left: 50, right: 50, bottom: 30, top: 40 },
  xAxis: { type: 'category', data: telemetry.value.map(t => t.time) },
  yAxis: [
    { type: 'value', name: '电压 (V)', min: 2.5, max: 4.0 },
    { type: 'value', name: '温度 (°C)', min: 15, max: 60 },
  ],
  series: [
    { name: '电压 (V)', type: 'line', data: telemetry.value.map(t => t.voltage), smooth: true },
    { name: '温度 (°C)', type: 'line', yAxisIndex: 1, data: telemetry.value.map(t => t.temperature), smooth: true },
  ],
}))

function formatEventType(type: string): string {
  const map: Record<string, string> = {
    BATTERY_REGISTERED: '注册登记', BATTERY_ADMITTED: '入库登记',
    PASSPORT_CREATED: '护照初始化', PASSPORT_UPDATED: '护照更新',
    SCORE_CALCULATED: '评分计算', SCORE_OVERRIDDEN: '评分覆盖',
    BATCH_FROZEN: '批次冻结', WORK_ORDER_CREATED: '工单创建',
    WORK_ORDER_COMPLETED: '工单完成', REPAIR_COMPLETED: '返修完成',
    RETEST_PASSED: '复测通过', INSPECTION_UPLOADED: '检测上传',
    BATTERY_SHIPPED: '电池出库',
  }
  return map[type] || type
}

async function loadTelemetry() {
  if (!battery.value) return
  try {
    const res = await request.get(`/telemetry/battery/${battery.value.id}/recent`)
    const data = (res as any).data
    telemetry.value = data.map((t: any) => ({
      time: new Date(t.recordedAt).toLocaleTimeString(),
      voltage: t.voltage,
      temperature: t.temperature,
    })).reverse()
  } catch {}
}

async function checkQuality() {
  if (!battery.value) return
  try {
    const res = await request.get(`/telemetry/quality/${battery.value.id}`)
    qualityIssues.value = (res as any).data
  } catch {}
}

onMounted(async () => {
  const id = Number(route.params.id)
  try { battery.value = (await batteryApi.getById(id)).data } catch {}
  try { passport.value = (await passportApi.getByBatteryId(id)).data } catch {}
  try { events.value = (await auditApi.getByBatteryId(id)).data } catch {}
  try {
    const res = await request.get(`/scoring/battery/${id}/history`)
    scoringHistory.value = (res as any).data
  } catch {}
  loadTelemetry()
})
</script>
