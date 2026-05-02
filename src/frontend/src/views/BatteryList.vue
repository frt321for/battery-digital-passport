<template>
  <n-card title="电池包列表">
    <template #header-extra>
      <n-space>
        <n-input placeholder="搜索编号..." style="width: 200px;" clearable />
        <n-select placeholder="状态筛选" style="width: 140px;" :options="statusOptions" clearable />
        <n-select placeholder="批次筛选" style="width: 140px;" :options="[]" clearable />
      </n-space>
    </template>

    <n-data-table
      :columns="columns"
      :data="data"
      :pagination="pagination"
      :bordered="false"
    />
  </n-card>
</template>

<script setup lang="ts">
import { ref, h } from 'vue'
import { NCard, NDataTable, NSpace, NInput, NSelect, NTag } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { useRouter } from 'vue-router'

const router = useRouter()

const statusOptions = [
  { label: '已入库', value: 'stored' },
  { label: '待检测', value: 'pending_inspection' },
  { label: '待评分', value: 'pending_scoring' },
  { label: '待返修', value: 'pending_repair' },
  { label: '已出库', value: 'shipped' },
  { label: '已报废', value: 'scrapped' },
]

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  stored: { label: '已入库', type: 'info' },
  pending_inspection: { label: '待检测', type: 'warning' },
  pending_scoring: { label: '待评分', type: 'warning' },
  pending_repair: { label: '待返修', type: 'error' },
  shipped: { label: '已出库', type: 'success' },
  scrapped: { label: '已报废', type: 'default' },
}

const columns: DataTableColumns<any> = [
  { title: '编号', key: 'code', width: 160 },
  { title: '型号', key: 'model', width: 140 },
  { title: '批次', key: 'batchName', width: 120 },
  { title: '来源', key: 'source', width: 120 },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row) {
      const s = statusMap[row.status] || { label: row.status, type: 'default' }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180 },
]

const data = ref([
  { id: 1, code: 'BAT-2026-0001', model: 'LFP-355Ah', batchName: 'BATCH-001', source: '某新能源车企', status: 'stored', createdAt: '2026-04-20 10:30' },
  { id: 2, code: 'BAT-2026-0002', model: 'NMC-200Ah', batchName: 'BATCH-001', source: '某新能源车企', status: 'pending_inspection', createdAt: '2026-04-20 10:35' },
  { id: 3, code: 'BAT-2026-0003', model: 'LFP-355Ah', batchName: 'BATCH-002', source: '储能电站', status: 'pending_scoring', createdAt: '2026-04-21 09:00' },
])

const pagination = { pageSize: 20 }
</script>
