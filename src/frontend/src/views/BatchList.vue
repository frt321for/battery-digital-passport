<template>
  <n-card title="批次管理">
    <template #header-extra>
      <n-button type="primary" @click="showCreate = true">新建批次</n-button>
    </template>

    <n-data-table :columns="columns" :data="data" :loading="loading" :bordered="false" />
  </n-card>

  <n-modal v-model:show="showCreate" preset="dialog" title="新建批次" style="width: 480px;">
    <n-form :model="form" label-placement="left" label-width="80">
      <n-form-item label="批次编号">
        <n-input v-model:value="form.name" placeholder="如：BATCH-2026-001" />
      </n-form-item>
      <n-form-item label="来源">
        <n-input v-model:value="form.source" placeholder="来源渠道" />
      </n-form-item>
      <n-form-item label="风险标签">
        <n-select v-model:value="form.riskTag" :options="riskTagOptions" placeholder="选择风险标签" />
      </n-form-item>
    </n-form>
    <template #action>
      <n-button @click="showCreate = false">取消</n-button>
      <n-button type="primary" :loading="creating" @click="handleCreate">创建</n-button>
    </template>
  </n-modal>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NDataTable, NButton, NTag, NModal, NForm, NFormItem, NInput, NSelect, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { batchApi, type Batch } from '@/api/battery'

const router = useRouter()
const message = useMessage()
const loading = ref(false)
const creating = ref(false)
const showCreate = ref(false)
const data = ref<Batch[]>([])

const form = reactive({ name: '', source: '', riskTag: '正常' })
const riskTagOptions = [
  { label: '正常', value: '正常' },
  { label: '高风险', value: '高风险' },
  { label: '待确认', value: '待确认' },
]

async function handleCreate() {
  if (!form.name.trim()) { message.warning('请输入批次编号'); return }
  creating.value = true
  try {
    await batchApi.create({ name: form.name, source: form.source, riskTag: form.riskTag })
    message.success('批次创建成功')
    showCreate.value = false
    form.name = ''
    form.source = ''
    form.riskTag = '正常'
    await loadData()
  } catch (e: any) {
    message.error(e?.response?.data?.error || e?.message || '创建失败')
  } finally { creating.value = false }
}

async function loadData() {
  loading.value = true
  try {
    const res = await batchApi.list({ size: 100 })
    data.value = res.data.content
  } catch {
    data.value = []
  } finally {
    loading.value = false
  }
}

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

onMounted(loadData)
</script>
