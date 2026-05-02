<template>
  <n-card title="电池包列表">
    <template #header-extra>
      <n-space>
        <n-input v-model:value="keyword" placeholder="搜索编号..." style="width: 200px;" clearable @clear="loadData" @keyup.enter="loadData" />
        <n-select v-model:value="statusFilter" placeholder="状态筛选" style="width: 140px;" :options="statusOptions" clearable @update:value="loadData" />
        <n-button type="primary" @click="loadData">查询</n-button>
      </n-space>
    </template>

    <n-data-table
      :columns="columns"
      :data="data"
      :loading="loading"
      :pagination="pagination"
      :bordered="false"
      remote
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />
  </n-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NDataTable, NSpace, NInput, NSelect, NButton, NTag } from 'naive-ui'
import type { DataTableColumns, PaginationProps } from 'naive-ui'
import { batteryApi, type BatteryPack } from '@/api/battery'

const router = useRouter()
const loading = ref(false)
const data = ref<BatteryPack[]>([])
const keyword = ref('')
const statusFilter = ref<string | null>(null)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

const statusOptions = [
  { label: '已入库', value: 'ADMITTED' },
  { label: '待检测', value: 'PENDING_INSPECTION' },
  { label: '待评分', value: 'PENDING_SCORING' },
  { label: '待返修', value: 'PENDING_REPAIR' },
  { label: '已出库', value: 'SHIPPED' },
  { label: '已报废', value: 'SCRAPPED' },
  { label: '已冻结', value: 'FROZEN' },
]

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
  { title: '批次', key: 'batchName', width: 120 },
  { title: '来源', key: 'source', width: 120 },
  {
    title: '状态', key: 'status', width: 100,
    render(row) {
      const s = statusMap[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180 },
]

const pagination = reactive<PaginationProps>({
  page: 1,
  pageSize: 20,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50],
})

async function loadData() {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: page.value - 1,
      size: pageSize.value,
    }
    if (keyword.value) params.keyword = keyword.value
    if (statusFilter.value) params.status = statusFilter.value
    const res = await batteryApi.list(params)
    data.value = res.data.content
    total.value = res.data.totalElements
    pagination.itemCount = total.value
    pagination.page = page.value
    pagination.pageSize = pageSize.value
  } catch {
    data.value = []
  } finally {
    loading.value = false
  }
}

function handlePageChange(p: number) {
  page.value = p
  loadData()
}

function handlePageSizeChange(s: number) {
  pageSize.value = s
  page.value = 1
  loadData()
}

onMounted(loadData)
</script>
