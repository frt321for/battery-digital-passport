<template>
  <n-card title="批次管理">
    <template #header-extra>
      <n-button type="primary">新建批次</n-button>
    </template>

    <n-data-table :columns="columns" :data="data" :bordered="false" />
  </n-card>
</template>

<script setup lang="ts">
import { ref, h } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NDataTable, NButton, NTag } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'

const router = useRouter()

const columns: DataTableColumns<any> = [
  { title: '批次编号', key: 'name', width: 160 },
  { title: '来源', key: 'source', width: 180 },
  { title: '电池数量', key: 'count', width: 100 },
  {
    title: '风险标签',
    key: 'riskTag',
    width: 120,
    render(row) {
      return h(NTag, { type: row.riskTag === '高风险' ? 'error' : 'success', size: 'small' }, { default: () => row.riskTag })
    },
  },
  {
    title: '冻结状态',
    key: 'frozen',
    width: 100,
    render(row) {
      return row.frozen
        ? h(NTag, { type: 'error', size: 'small' }, { default: () => '已冻结' })
        : h(NTag, { type: 'success', size: 'small' }, { default: () => '正常' })
    },
  },
  { title: '创建时间', key: 'createdAt', width: 180 },
]

const data = ref([
  { id: 1, name: 'BATCH-001', source: '某新能源车企', count: 50, riskTag: '正常', frozen: false, createdAt: '2026-04-20' },
  { id: 2, name: 'BATCH-002', source: '储能电站', count: 30, riskTag: '高风险', frozen: true, createdAt: '2026-04-21' },
])
</script>
