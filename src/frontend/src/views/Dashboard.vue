<template>
  <div class="dashboard">
    <n-grid :cols="4" :x-gap="16" :y-gap="16">
      <n-gi>
        <n-card>
          <n-statistic label="电池包总数" :value="stats.totalBatteries">
            <template #prefix>
              <n-icon color="#2080F0"><BatteryChargingOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="风险资产" :value="stats.riskCount" value-style="color: #e8800c;">
            <template #prefix>
              <n-icon color="#e8800c"><WarningOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="冻结批次" :value="stats.frozenBatches" value-style="color: #d03050;">
            <template #prefix>
              <n-icon color="#d03050"><SnowOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="待处理工单" :value="stats.pendingOrders">
            <template #prefix>
              <n-icon color="#18a058"><ClipboardOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
    </n-grid>

    <n-grid :cols="2" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="库存状态分布">
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
            图表区域 — 待接入 ECharts
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="出库趋势">
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
            图表区域 — 待接入 ECharts
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="最近入库" style="margin-top: 16px;">
      <n-data-table :columns="columns" :data="recentBatteries" :bordered="false" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { NGrid, NGi, NCard, NStatistic, NIcon, NDataTable, NTag } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import {
  BatteryChargingOutline,
  WarningOutline,
  SnowOutline,
  ClipboardOutline,
} from '@vicons/ionicons5'
import { batteryApi, type BatteryPack } from '@/api/battery'

const stats = ref({
  totalBatteries: 0,
  riskCount: 0,
  frozenBatches: 0,
  pendingOrders: 0,
})

const recentBatteries = ref<BatteryPack[]>([])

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
  { title: '编号', key: 'code', width: 160 },
  { title: '型号', key: 'model', width: 140 },
  { title: '批次', key: 'batchName', width: 120 },
  { title: '来源', key: 'source', width: 120 },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row) {
      const s = statusMap[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180 },
]

onMounted(async () => {
  try {
    const res = await batteryApi.list({ size: 5, sort: 'createdAt,desc' })
    recentBatteries.value = res.data.content
    stats.value.totalBatteries = res.data.totalElements
  } catch {
    // 使用占位数据
    stats.value = { totalBatteries: 0, riskCount: 0, frozenBatches: 0, pendingOrders: 0 }
  }
})
</script>
