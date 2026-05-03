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
              :time="formatTime(log.createdAt)" />
          </n-timeline>
          <n-empty v-else description="暂无审计日志" />
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="批次内电池包" style="margin-top: 16px;">
      <template #header-extra>
        <n-space>
          <n-button size="small" @click="batchScoreAll">批量评分</n-button>
          <n-button size="small" @click="handleBatchExport">批量导出</n-button>
        </n-space>
      </template>
      <n-data-table :columns="columns" :data="batteries" :loading="loading" :bordered="false" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NStatistic, NDataTable, NTag, NAlert, NButton, NSpace, NTimeline, NTimelineItem, NEmpty, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { batchApi, batteryApi, auditApi, type Batch, type BatteryPack, type LifecycleEvent } from '@/api/battery'
import request from '@/api/request'
import { BATTERY_STATUS_MAP, formatEventType, formatTime } from '@/utils/constants'

const router = useRouter()
const route = useRoute()
const message = useMessage()
const batch = ref<Batch | null>(null)
const batteries = ref<BatteryPack[]>([])
const anomalies = ref<any[]>([])
const auditLogs = ref<LifecycleEvent[]>([])
const loading = ref(false)
const stats = reactive({ total: 0, inspected: 0, risk: 0 })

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
      const s = BATTERY_STATUS_MAP[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180, render(row) { return formatTime(row.createdAt) } },
]

async function handleUnfreeze() {
  if (!batch.value) return
  try {
    await batchApi.unfreeze(batch.value.id)
    batch.value.frozen = false
  } catch (e: any) {
    message.error('解冻失败: ' + (e?.message || '未知错误'))
  }
}

function handleBatchExport() {
  if (!batch.value) return
  // 跳转到护照导出页面，并传递批次 ID 作为查询参数
  router.push({ path: '/passport-export', query: { batchId: String(batch.value.id) } })
}

async function batchScoreAll() {
  let failed = 0
  for (const bat of batteries.value) {
    try { await request.post(`/scoring/battery/${bat.id}/score`) } catch (e: any) {
      console.error(`电池 ${bat.code} 评分失败:`, e?.message)
      failed++
    }
  }
  if (failed > 0) {
    message.warning(`批量评分完成，${failed} 个电池评分失败`)
  }
}

onMounted(async () => {
  const id = Number(route.params.id)
  try { batch.value = (await batchApi.getById(id)).data } catch (e: any) {
    console.error('批次详情加载失败:', e?.message)
    message.error('加载批次详情失败')
  }

  loading.value = true
  try {
    const res = await batteryApi.list({ batchId: id, size: 100 })
    batteries.value = res.data.content
    stats.total = res.data.totalElements
  } catch { batteries.value = [] }
  finally { loading.value = false }

  // Load audit logs for batteries in batch (limit to first 20 to avoid N+1)
  const batterySubset = batteries.value.slice(0, 20)
  const logPromises = batterySubset.map(bat =>
    auditApi.getByBatteryId(bat.id).catch(() => ({ data: [] }))
  )
  const logResults = await Promise.all(logPromises)
  for (const logs of logResults) {
    auditLogs.value.push(...logs.data)
  }
  auditLogs.value.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
})
</script>
