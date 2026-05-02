<template>
  <n-card title="批次管理">
    <template #header-extra>
      <n-button type="primary">新建批次</n-button>
    </template>

    <n-data-table :columns="columns" :data="data" :loading="loading" :bordered="false" />
  </n-card>
</template>

<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NDataTable, NButton, NTag } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { batchApi, type Batch } from '@/api/battery'

const router = useRouter()
const loading = ref(false)
const data = ref<Batch[]>([])

const columns: DataTableColumns<Batch> = [
  {
    title: '批次编号', key: 'name', width: 160,
    render(row) {
      return h('a', {
        style: 'color: #2080f0; cursor: pointer; font-weight: 500;',
        onClick: () => router.push(`/batches/${row.id}`),
      }, row.name)
    },
  },
  { title: '来源', key: 'source', width: 180 },
  {
    title: '风险标签', key: 'riskTag', width: 120,
    render(row) {
      const isHigh = row.riskTag === '高风险'
      return h(NTag, { type: isHigh ? 'error' : 'success', size: 'small' }, { default: () => row.riskTag || '正常' })
    },
  },
  {
    title: '冻结状态', key: 'frozen', width: 100,
    render(row) {
      return row.frozen
        ? h(NTag, { type: 'error', size: 'small' }, { default: () => '已冻结' })
        : h(NTag, { type: 'success', size: 'small' }, { default: () => '正常' })
    },
  },
  { title: '创建时间', key: 'createdAt', width: 180 },
]

onMounted(async () => {
  loading.value = true
  try {
    const res = await batchApi.list({ size: 100 })
    data.value = res.data.content
  } catch {
    data.value = []
  } finally {
    loading.value = false
  }
})
</script>
