<template>
  <div>
    <n-page-header :title="batch?.name || '批次详情'" @back="router.back()" />

    <n-grid :cols="4" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card>
          <n-statistic label="电池总数" :value="stats.total" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="已检测" :value="stats.inspected" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="风险资产" :value="stats.risk" value-style="color: #e8800c;" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic :label="batch?.frozen ? '已冻结' : '正常'" :value="batch?.frozen ? '冻结中' : '正常'" :value-style="batch?.frozen ? 'color: #d03050' : 'color: #18a058'" />
        </n-card>
      </n-gi>
    </n-grid>

    <n-card v-if="batch?.frozen" title="冻结信息" style="margin-top: 16px;">
      <n-alert type="error" :title="`冻结原因: ${batch.frozenReason || '未填写'}`">
        此批次已被冻结，批次内资产只能进入调查、复测或解冻审批。
      </n-alert>
      <n-button style="margin-top: 12px;" @click="handleUnfreeze">申请解冻</n-button>
    </n-card>

    <n-card title="批次内电池包" style="margin-top: 16px;">
      <n-data-table :columns="columns" :data="batteries" :loading="loading" :bordered="false" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NStatistic, NDataTable, NTag, NAlert, NButton } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { batchApi, batteryApi, type Batch, type BatteryPack } from '@/api/battery'

const router = useRouter()
const route = useRoute()
const batch = ref<Batch | null>(null)
const batteries = ref<BatteryPack[]>([])
const loading = ref(false)
const stats = reactive({ total: 0, inspected: 0, risk: 0 })

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  ADMITTED: { label: '已入库', type: 'info' },
  PENDING_INSPECTION: { label: '待检测', type: 'warning' },
  PENDING_SCORING: { label: '待评分', type: 'warning' },
  PENDING_REPAIR: { label: '待返修', type: 'error' },
  SHIPPED: { label: '已出库', type: 'success' },
  SCRAPPED: { label: '已报废', type: 'default' },
  FROZEN: { label: '已冻结', type: 'error' },
}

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

async function handleUnfreeze() {
  if (!batch.value) return
  await batchApi.unfreeze(batch.value.id)
  batch.value.frozen = false
}

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const res = await batchApi.getById(id)
    batch.value = res.data
  } catch { /* ignore */ }

  loading.value = true
  try {
    const res = await batteryApi.list({ batchId: id, size: 100 })
    batteries.value = res.data.content
    stats.total = res.data.totalElements
  } catch {
    batteries.value = []
  } finally {
    loading.value = false
  }
})
</script>
