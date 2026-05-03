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
          <div style="height: 300px;">
            <v-chart :option="pieOption" autoresize />
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="出库趋势">
          <div style="height: 300px;">
            <v-chart v-if="hasShipmentData" :option="barOption" autoresize />
            <n-empty v-else description="暂无出库数据" style="height: 100%; display: flex; align-items: center; justify-content: center;" />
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
import { ref, computed, onMounted, h } from 'vue'
import { NGrid, NGi, NCard, NStatistic, NIcon, NDataTable, NTag, NEmpty } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import VChart from 'vue-echarts'

use([CanvasRenderer, PieChart, BarChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])
import {
  BatteryChargingOutline,
  WarningOutline,
  SnowOutline,
  ClipboardOutline,
} from '@vicons/ionicons5'
import { batteryApi, type BatteryPack } from '@/api/battery'
import request from '@/api/request'
import { BATTERY_STATUS_MAP, formatTime } from '@/utils/constants'

const stats = ref({
  totalBatteries: 0,
  riskCount: 0,
  frozenBatches: 0,
  pendingOrders: 0,
})

const recentBatteries = ref<BatteryPack[]>([])
const statusCounts = ref<Record<string, number>>({})

const pieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '65%'],
    label: { show: true, formatter: '{b}\n{c}' },
    data: Object.entries(statusCounts.value).map(([key, val]) => ({
      name: BATTERY_STATUS_MAP[key]?.label || key,
      value: val,
    })),
  }],
}))

const shipmentData = ref<{ date: string; count: number }[]>([])
const hasShipmentData = computed(() => shipmentData.value.length > 0)

const barOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: shipmentData.value.map(d => d.date) },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar',
    data: shipmentData.value.map(d => d.count),
    itemStyle: { color: '#2080F0', borderRadius: [4, 4, 0, 0] },
  }],
}))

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
      const s = BATTERY_STATUS_MAP[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180, render(row) { return formatTime(row.createdAt) } },
]

onMounted(async () => {
  try {
    const res = await batteryApi.list({ size: 5, sort: 'createdAt,desc' })
    recentBatteries.value = res.data.content
    stats.value.totalBatteries = res.data.totalElements
  } catch (e: any) {
    console.error('电池列表加载失败:', e?.message)
  }

  // Load status distribution from dashboard API
  try {
    const res = await request.get('/dashboard/status-counts')
    statusCounts.value = (res as any).data || {}
  } catch (e: any) {
    console.error('状态分布加载失败:', e?.message)
    // Fallback: use limited query
    try {
      const all = await batteryApi.list({ size: 500 })
      const counts: Record<string, number> = {}
      for (const bat of all.data.content) {
        counts[bat.status] = (counts[bat.status] || 0) + 1
      }
      statusCounts.value = counts
    } catch (e: any) {
      console.error('状态分布回退加载失败:', e?.message)
    }
  }

  // Load work order stats
  try {
    const res = await request.get('/workorders/stats')
    const data = (res as any).data
    stats.value.pendingOrders = (data?.pending || 0) + (data?.inProgress || 0)
  } catch (e: any) {
    console.error('工单统计加载失败:', e?.message)
  }

  // Shipment trend: no backend endpoint yet, show empty state
  shipmentData.value = []
})
</script>
