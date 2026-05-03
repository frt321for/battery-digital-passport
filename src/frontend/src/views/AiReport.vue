<template>
  <div>
    <n-card title="AI 报告助手">
      <n-alert type="info" style="margin-bottom: 16px;">
        选择电池包，AI 将基于评分、工单和事件链生成解释和报告草稿。生成内容需人工确认后才能归档。
      </n-alert>

      <n-space>
        <n-input v-model:value="batteryId" placeholder="输入电池包 ID" style="width: 160px;" />
        <n-button @click="explainScoring" :loading="loading" :disabled="loading">评分解释</n-button>
        <n-button @click="suggestRepair" :loading="loading" :disabled="loading">返修建议</n-button>
        <n-button @click="exportReport" :loading="loading" :disabled="loading" type="primary">出库报告</n-button>
        <n-button v-if="loading" type="error" @click="cancelRequest">取消</n-button>
      </n-space>
      <div v-if="loading" style="margin-top: 8px; color: #999; font-size: 12px;">
        AI 正在生成中，请稍候（可能需要 10-30 秒）... <a style="color:#2080f0;cursor:pointer;" @click="cancelRequest">取消请求</a>
      </div>
    </n-card>

    <n-card v-if="result" title="AI 生成结果" style="margin-top: 16px;">
      <template #header-extra>
        <n-space>
          <n-button size="small" @click="confirmAndArchive">确认归档</n-button>
          <n-button size="small" @click="result = ''">清空</n-button>
        </n-space>
      </template>
      <div class="markdown-body" v-html="sanitizedResult" style="font-size: 13px; line-height: 1.8; color: #1a1a2e;"></div>
    </n-card>

    <n-card v-if="error" title="错误" style="margin-top: 16px;">
      <n-alert type="error">{{ error }}</n-alert>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { NCard, NAlert, NSpace, NInput, NButton, useMessage } from 'naive-ui'
import DOMPurify from 'dompurify'
import request from '@/api/request'

const message = useMessage()
const batteryId = ref('')
const loading = ref(false)
const result = ref('')
const error = ref('')
const reportType = ref('')
let abortController: AbortController | null = null

const sanitizedResult = computed(() => DOMPurify.sanitize(renderedResult.value))

const renderedResult = computed(() => {
  if (!result.value) return ''
  return result.value
    .replace(/^### (.+)$/gm, '<h4 style="margin:16px 0 8px;color:#1a1a2e;">$1</h4>')
    .replace(/^## (.+)$/gm, '<h3 style="margin:20px 0 10px;color:#1a1a2e;">$1</h3>')
    .replace(/^# (.+)$/gm, '<h2 style="margin:24px 0 12px;color:#1a1a2e;">$1</h2>')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.+?)\*/g, '<em>$1</em>')
    .replace(/^- (.+)$/gm, '<li style="margin-left:20px;">$1</li>')
    .replace(/^\d+\. (.+)$/gm, '<li style="margin-left:20px;list-style-type:decimal;">$1</li>')
    .replace(/\n\n/g, '<br/><br/>')
    .replace(/\n/g, '<br/>')
})

function cancelRequest() {
  if (abortController) {
    abortController.abort()
    abortController = null
  }
  loading.value = false
  message.info('请求已取消')
}

async function callAiApi(url: string, extractKey: string, type: string) {
  if (!batteryId.value) return
  loading.value = true
  result.value = ''
  error.value = ''
  abortController = new AbortController()
  try {
    const res = await request.get<any>(url, { signal: abortController.signal })
    result.value = (res as any).data?.[extractKey] || 'AI 返回内容为空'
    reportType.value = type
  } catch (e: any) {
    if (e?.name === 'CanceledError' || e?.name === 'AbortError') return
    error.value = e?.message || '生成失败，请检查网络或 AI 服务配置'
  } finally {
    loading.value = false
    abortController = null
  }
}

async function explainScoring() {
  await callAiApi(`/ai/explain-scoring/${batteryId.value}`, 'explanation', 'scoring')
}

async function suggestRepair() {
  await callAiApi(`/ai/suggest-repair/${batteryId.value}`, 'suggestion', 'repair')
}

async function exportReport() {
  await callAiApi(`/ai/export-report/${batteryId.value}`, 'report', 'export')
}

async function confirmAndArchive() {
  if (!batteryId.value || !result.value) {
    message.warning('无内容可归档')
    return
  }
  try {
    await request.post('/ai/archive-report', {
      batteryId: Number(batteryId.value),
      reportType: reportType.value,
      content: result.value,
    })
    message.success('报告已归档')
    result.value = ''
  } catch (e: any) {
    message.error('归档失败: ' + (e?.message || '未知错误'))
  }
}
</script>
