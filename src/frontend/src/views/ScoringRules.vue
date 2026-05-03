<template>
  <div>
    <n-card title="评分规则管理">
      <template #header-extra>
        <n-button type="primary" @click="showCreate = true">新建规则</n-button>
      </template>
      <n-data-table :columns="columns" :data="rules" :loading="loading" :bordered="false" />
    </n-card>

    <n-modal v-model:show="showCreate" preset="dialog" title="新建评分规则" style="width: 500px;">
      <n-form :model="form" label-placement="left" label-width="80">
        <n-form-item label="规则名称">
          <n-input v-model:value="form.name" placeholder="如：高温检测" />
        </n-form-item>
        <n-form-item label="描述">
          <n-input v-model:value="form.description" placeholder="规则说明" />
        </n-form-item>
        <n-form-item label="检测字段">
          <n-select v-model:value="form.field" :options="fieldOptions" />
        </n-form-item>
        <n-form-item label="运算符">
          <n-select v-model:value="form.op" :options="opOptions" />
        </n-form-item>
        <n-form-item label="阈值">
          <n-input-number v-model:value="form.value" />
        </n-form-item>
        <n-form-item label="风险等级">
          <n-select v-model:value="form.riskLevel" :options="riskOptions" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showCreate = false">取消</n-button>
        <n-button type="primary" @click="handleCreate">创建</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import { NCard, NDataTable, NButton, NTag, NModal, NForm, NFormItem, NInput, NSelect, NInputNumber, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import request from '@/api/request'

interface Rule {
  id: number
  name: string
  description: string
  conditionExpr: string
  riskLevel: string
  enabled: boolean
  createdAt: string
}

const message = useMessage()
const loading = ref(false)
const rules = ref<Rule[]>([])
const showCreate = ref(false)

const form = reactive({
  name: '',
  description: '',
  field: 'temperature',
  op: '>',
  value: 50,
  riskLevel: 'HIGH',
})

const fieldOptions = [
  { label: '温度', value: 'temperature' },
  { label: '电压', value: 'voltage' },
  { label: '循环次数', value: 'cycleCount' },
]

const opOptions = [
  { label: '大于 (>)', value: '>' },
  { label: '小于 (<)', value: '<' },
  { label: '大于等于 (>=)', value: '>=' },
  { label: '小于等于 (<=)', value: '<=' },
]

const riskOptions = [
  { label: '低风险', value: 'LOW' },
  { label: '中风险', value: 'MEDIUM' },
  { label: '高风险', value: 'HIGH' },
  { label: '严重', value: 'CRITICAL' },
]

const riskMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  LOW: { label: '低风险', type: 'success' },
  MEDIUM: { label: '中风险', type: 'warning' },
  HIGH: { label: '高风险', type: 'error' },
  CRITICAL: { label: '严重', type: 'error' },
}

const columns: DataTableColumns<Rule> = [
  { title: '规则名称', key: 'name', width: 150 },
  { title: '描述', key: 'description', width: 200 },
  {
    title: '条件', key: 'conditionExpr', width: 200,
    render(row) {
      try {
        const c = JSON.parse(row.conditionExpr)
        if (!c || typeof c !== 'object') return row.conditionExpr || '-'
        const field = c.field ?? '?'
        const op = c.op ?? '?'
        const value = c.value ?? '?'
        return `${field} ${op} ${value}`
      } catch { return row.conditionExpr || '-' }
    },
  },
  {
    title: '风险等级', key: 'riskLevel', width: 100,
    render(row) {
      const s = riskMap[row.riskLevel] || { label: row.riskLevel, type: 'default' as const }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
  {
    title: '状态', key: 'enabled', width: 80,
    render(row) {
      return h(NTag, { type: row.enabled ? 'success' : 'default', size: 'small' }, { default: () => row.enabled ? '启用' : '禁用' })
    },
  },
]

async function loadRules() {
  loading.value = true
  try {
    const res = await request.get('/scoring/rules')
    rules.value = Array.isArray((res as any).data) ? (res as any).data : []
  } catch (e: any) {
    console.error('评分规则加载失败:', e?.message)
    rules.value = []
  } finally { loading.value = false }
}

async function handleCreate() {
  const conditionExpr = JSON.stringify({ field: form.field, op: form.op, value: form.value })
  try {
    await request.post('/scoring/rules', {
      name: form.name,
      description: form.description,
      conditionExpr,
      riskLevel: form.riskLevel,
      conclusion: form.riskLevel === 'CRITICAL' ? 'SCRAP' : 'REPAIR',
    })
    showCreate.value = false
    message.success('规则创建成功')
    loadRules()
  } catch (e: any) {
    message.error('规则创建失败: ' + (e?.message || '未知错误'))
  }
}

onMounted(loadRules)
</script>
