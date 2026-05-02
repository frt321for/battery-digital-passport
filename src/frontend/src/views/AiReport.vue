<template>
  <div>
    <n-card title="AI 报告助手">
      <n-alert type="info" style="margin-bottom: 16px;">
        选择电池包，AI 将基于评分、工单和事件链生成解释和报告草稿。生成内容需人工确认后才能归档。
      </n-alert>

      <n-space>
        <n-input v-model:value="batteryId" placeholder="输入电池包 ID" style="width: 160px;" />
        <n-button @click="explainScoring" :loading="loading">评分解释</n-button>
        <n-button @click="suggestRepair" :loading="loading">返修建议</n-button>
        <n-button @click="exportReport" :loading="loading" type="primary">出库报告</n-button>
      </n-space>
      <div v-if="loading" style="margin-top: 8px; color: #999; font-size: 12px;">
        AI 正在生成中，请稍候（可能需要 10-30 秒）...
      </div>
    </n-card>

    <n-card v-if="result" title="AI 生成结果" style="margin-top: 16px;">
      <template #header-extra>
        <n-space>
          <n-button size="small" @click="confirmAndArchive">确认归档</n-button>
          <n-button size="small" @click="result = ''">清空</n-button>
        </n-space>
      </template>
      <pre style="white-space: pre-wrap; font-family: 'Inter', sans-serif; font-size: 13px; line-height: 1.6; color: #1a1a2e;">{{ result }}</pre>
    </n-card>

    <n-card v-if="error" title="错误" style="margin-top: 16px;">
      <n-alert type="error">{{ error }}</n-alert>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { NCard, NAlert, NSpace, NInput, NButton, useMessage } from 'naive-ui'
import request from '@/api/request'

const message = useMessage()
const batteryId = ref('')
const loading = ref(false)
const result = ref('')
const error = ref('')
const reportType = ref('')

async function explainScoring() {
  if (!batteryId.value) return
  loading.value = true
  result.value = ''
  error.value = ''
  try {
    const res = await request.get<any>(`/ai/explain-scoring/${batteryId.value}`)
    result.value = (res as any).data.explanation
    reportType.value = 'scoring'
  } catch (e: any) {
    error.value = e?.message || '生成失败，请检查网络或 AI 服务配置'
  } finally { loading.value = false }
}

async function suggestRepair() {
  if (!batteryId.value) return
  loading.value = true
  result.value = ''
  error.value = ''
  try {
    const res = await request.get<any>(`/ai/suggest-repair/${batteryId.value}`)
    result.value = (res as any).data.suggestion
    reportType.value = 'repair'
  } catch (e: any) {
    error.value = e?.message || '生成失败，请检查网络或 AI 服务配置'
  } finally { loading.value = false }
}

async function exportReport() {
  if (!batteryId.value) return
  loading.value = true
  result.value = ''
  error.value = ''
  try {
    const res = await request.get<any>(`/ai/export-report/${batteryId.value}`)
    result.value = (res as any).data.report
    reportType.value = 'export'
  } catch (e: any) {
    error.value = e?.message || '生成失败，请检查网络或 AI 服务配置'
  } finally { loading.value = false }
}

function confirmAndArchive() {
  message.success('报告已归档（功能待实现）')
}
</script>
