<template>
  <div>
    <n-page-header :title="batch?.name || '批次详情'" @back="router.back()" />

    <n-grid :cols="4" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card><n-statistic label="电池总数" :value="stats.total" /></n-card>
      </n-gi>
      <n-gi>
        <n-card><n-statistic label="已检测" :value="stats.inspected" /></n-card>
      </n-gi>
      <n-gi>
        <n-card><n-statistic label="风险资产" :value="stats.risk" value-style="color: #e8800c;" /></n-card>
      </n-gi>
      <n-gi>
        <n-card><n-statistic :label="batch?.frozen ? '已冻结' : '正常'" :value="batch?.frozen ? '冻结中' : '正常'" :value-style="batch?.frozen ? 'color: #d03050' : 'color: #18a058'" /></n-card>
      </n-gi>
    </n-grid>

    <n-card v-if="batch?.frozen" title="冻结信息" style="margin-top: 16px;">
      <n-alert type="error" :title="`冻结原因: ${batch.frozenReason || '未填写'}`">
        此批次已被冻结，批次内资产只能进入调查、复测或解冻审批。
      </n-alert>
      <n-button style="margin-top: 12px;" @click="handleUnfreeze">申请解冻</n-button>
    </n-card>

    <n-grid :cols="2" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="异常聚合">
          <n-data-table :columns="anomalyColumns" :data="anomalies" :bordered="false" size="small" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="审计日志">
          <n-timeline v-if="auditLogs.length > 0">
            <n-timeline-item v-for="log in auditLogs.slice(0, 8)" :key="log.id"
              :type="log.eventType.includes('FROZEN') ? 'error' : 'info'"
              :title="formatEventType(log.eventType)"
              :content="log.payload"
              :time="log.createdAt" />
          </n-timeline>
          <n-empty v-else description="暂无审计日志" />
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="批次内电池包" style="margin-top: 16px;">
      <template #header-extra>
        <n-space>
          <n-button size="small" @click="batchScoreAll">批量评分</n-button>
          <n-button size="small">批量导出</n-button>
        </n-space>
      </template>
      <n-data-table :columns="columns" :data="batteries" :loading="loading" :bordered="false" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NStatistic, NDataTable, NTag, NAlert, NButton, NSpace, NTimeline, NTimelineItem, NEmpty } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { batchApi, batteryApi, auditApi, type Batch, type BatteryPack, type LifecycleEvent } from '@/api/battery'
import request from '@/api/request'

const router = useRouter()
const route = useRoute()
const batch = ref<Batch | null>(null)
const batteries = ref<BatteryPack[]>([])
const anomalies = ref<any[]>([])
const auditLogs = ref<LifecycleEvent[]>([])
const loading = ref(false)
const stats = reactive({ total: 0, inspected: 0, risk: 0 })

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

const anomalyColumns: DataTableColumns<any> = [
  { title: '电池编号', key: 'code', width: 150 },
  { title: '异常类型', key: 'type', width: 120 },
  { title: '描述', key: 'description' },
]

const columns: DataTableColumns<BatteryPack> = [
  {
    title: '编号', key: 'code', width: 160,
    render(row) {
      return h('a', {
        style: 'color: #2080f0; cursor: pointer; font-weight: 500;',
        onClick: () => router.push(`/batteries/${row.id}`),
      }, row.code)
    },
  },
  { title: '型号', key: 'model', width: 140 },
  {
    title: '状态', key: 'status', width: 100,
    render(row) {
      const s = statusMap[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180 },
]

function formatEventType(type: string): string {
  const map: Record<string, string> = {
    BATTERY_ADMITTED: '入库登记', PASSPORT_CREATED: '护照初始化', PASSPORT_UPDATED: '护照更新',
    SCORE_CALCULATED: '评分计算', SCORE_OVERRIDDEN: '评分覆盖', BATCH_FROZEN: '批次冻结',
    WORK_ORDER_CREATED: '工单创建', WORK_ORDER_COMPLETED: '工单完成',
    REPAIR_COMPLETED: '返修完成', RETEST_PASSED: '复测通过',
    INSPECTION_UPLOADED: '检测上传', BATTERY_SHIPPED: '电池出库',
  }
  return map[type] || type
}

async function handleUnfreeze() {
  if (!batch.value) return
  await batchApi.unfreeze(batch.value.id)
  batch.value.frozen = false
}

async function batchScoreAll() {
  for (const bat of batteries.value) {
    try { await request.post(`/scoring/battery/${bat.id}/score`) } catch {}
  }
}

onMounted(async () => {
  const id = Number(route.params.id)
  try { batch.value = (await batchApi.getById(id)).data } catch {}

  loading.value = true
  try {
    const res = await batteryApi.list({ batchId: id, size: 100 })
    batteries.value = res.data.content
    stats.total = res.data.totalElements
  } catch { batteries.value = [] }
  finally { loading.value = false }

  // Load audit logs for all batteries in batch
  for (const bat of batteries.value) {
    try {
      const logs = await auditApi.getByBatteryId(bat.id)
      auditLogs.value.push(...logs.data)
    } catch {}
  }
  auditLogs.value.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
})
</script>
