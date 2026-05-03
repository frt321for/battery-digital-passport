<template>
  <n-card title="工单工作台">
    <template #header-extra>
      <n-space>
        <n-select v-model:value="statusFilter" placeholder="状态筛选" style="width: 140px;" :options="statusOptions" clearable @update:value="loadData" />
        <n-button type="primary" @click="showCreate = true">新建工单</n-button>
      </n-space>
    </template>

    <n-data-table :columns="columns" :data="data" :loading="loading" :bordered="false" />
  </n-card>

  <n-modal v-model:show="showCreate" preset="dialog" title="新建工单" style="width: 500px;">
    <n-form :model="form" label-placement="left" label-width="80">
      <n-form-item label="工单类型">
        <n-select v-model:value="form.type" :options="typeOptions" />
      </n-form-item>
      <n-form-item label="电池包ID">
        <n-input v-model:value="form.batteryId" @input="(v: string) => { form.batteryId = v.replace(/\D/g, '') }" />
      </n-form-item>
      <n-form-item label="描述">
        <n-input v-model:value="form.description" type="textarea" />
      </n-form-item>
      <n-form-item label="负责人">
        <n-input v-model:value="form.assignee" />
      </n-form-item>
    </n-form>
    <template #action>
      <n-button @click="showCreate = false">取消</n-button>
      <n-button type="primary" @click="handleCreate">创建</n-button>
    </template>
  </n-modal>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NDataTable, NButton, NTag, NSpace, NSelect, NModal, NForm, NFormItem, NInput, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import request from '@/api/request'
import { formatTime } from '@/utils/constants'

interface WorkOrder {
  id: number
  type: string
  status: string
  batteryId: number | null
  assignee: string | null
  description: string
  result: string | null
  createdAt: string
}

const router = useRouter()
const message = useMessage()
const loading = ref(false)
const data = ref<WorkOrder[]>([])
const statusFilter = ref<string | null>(null)
const showCreate = ref(false)

const form = reactive({
  type: 'REPAIR',
  batteryId: '' as string,
  description: '',
  assignee: '',
})

const statusOptions = [
  { label: '待分派', value: 'PENDING' },
  { label: '处理中', value: 'IN_PROGRESS' },
  { label: '待复核', value: 'REVIEW' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已驳回', value: 'REJECTED' },
]

const typeOptions = [
  { label: '返修', value: 'REPAIR' },
  { label: '复测', value: 'RETEST' },
  { label: '封存', value: 'SEAL' },
  { label: '报废', value: 'SCRAP' },
  { label: '出库检查', value: 'EXPORT_CHECK' },
  { label: '异常调查', value: 'INVESTIGATION' },
]

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  PENDING: { label: '待分派', type: 'warning' },
  IN_PROGRESS: { label: '处理中', type: 'info' },
  REVIEW: { label: '待复核', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  REJECTED: { label: '已驳回', type: 'error' },
  CANCELLED: { label: '已取消', type: 'default' },
}

const typeMap: Record<string, string> = {
  REPAIR: '返修',
  RETEST: '复测',
  SEAL: '封存',
  SCRAP: '报废',
  EXPORT_CHECK: '出库检查',
  INVESTIGATION: '异常调查',
}

const columns: DataTableColumns<WorkOrder> = [
  {
    title: 'ID', key: 'id', width: 60,
    render(row) {
      return h('a', {
        style: 'color: #2080f0; cursor: pointer; font-weight: 500;',
        onClick: () => router.push(`/workorders/${row.id}`),
      }, String(row.id))
    },
  },
  {
    title: '类型', key: 'type', width: 100,
    render(row) { return typeMap[row.type] || row.type },
  },
  {
    title: '状态', key: 'status', width: 100,
    render(row) {
      const s = statusMap[row.status] || { label: row.status, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  { title: '电池包', key: 'batteryId', width: 100 },
  { title: '负责人', key: 'assignee', width: 100 },
  { title: '描述', key: 'description', ellipsis: { tooltip: true } },
  { title: '创建时间', key: 'createdAt', width: 160, render(row) { return formatTime(row.createdAt) } },
]

async function loadData() {
  loading.value = true
  try {
    const params: Record<string, any> = { size: 100 }
    if (statusFilter.value) params.status = statusFilter.value
    const res = await request.get('/workorders', { params })
    const responseData = (res as any).data
    data.value = responseData?.content ?? (Array.isArray(responseData) ? responseData : [])
  } catch (e: any) {
    console.error('工单列表加载失败:', e?.message)
    data.value = []
  } finally { loading.value = false }
}

async function handleCreate() {
  try {
    await request.post('/workorders', form)
    showCreate.value = false
    message.success('工单创建成功')
    loadData()
  } catch (e: any) {
    message.error('工单创建失败: ' + (e?.message || '未知错误'))
  }
}

onMounted(loadData)
</script>
