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
import { NCard, NDataTable, NSpace, NInput, NSelect, NButton, NTag, useMessage } from 'naive-ui'
import type { DataTableColumns, PaginationProps } from 'naive-ui'
import { batteryApi, type BatteryPack } from '@/api/battery'
import { BATTERY_STATUS_MAP, BATTERY_STATUS_OPTIONS, formatTime } from '@/utils/constants'

const router = useRouter()
const message = useMessage()
const loading = ref(false)
const data = ref<BatteryPack[]>([])
const keyword = ref('')
const statusFilter = ref<string | null>(null)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

const statusOptions = BATTERY_STATUS_OPTIONS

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
      const s = BATTERY_STATUS_MAP[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '入库时间', key: 'createdAt', width: 180, render(row) { return formatTime(row.createdAt) } },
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
  } catch (e: any) {
    data.value = []
    message.error('电池列表加载失败: ' + (e?.message || '未知错误'))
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
