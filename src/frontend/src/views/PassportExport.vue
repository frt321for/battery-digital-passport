<template>
  <div>
    <n-card title="护照导出">
      <n-alert type="info" style="margin-bottom: 16px;">
        选择电池包和导出场景，预览后生成文件。支持出库、审计、售后三种信息密度。
      </n-alert>

      <n-space>
        <n-input v-model:value="batteryId" placeholder="电池包 ID" style="width: 160px;" />
        <n-select v-model:value="scene" :options="sceneOptions" style="width: 140px;" />
        <n-button type="primary" @click="preview" :loading="loading">预览</n-button>
        <n-button @click="download" :disabled="!archive">下载 JSON</n-button>
        <n-button @click="downloadText" :disabled="!batteryId">下载 TXT 档案</n-button>
        <n-button @click="downloadCsv">下载 CSV 全量</n-button>
      </n-space>
    </n-card>

    <n-card v-if="archive" title="预览" style="margin-top: 16px;">
      <n-descriptions :column="2" label-placement="left" bordered size="small">
        <n-descriptions-item label="电池编号">{{ archive.battery?.code }}</n-descriptions-item>
        <n-descriptions-item label="型号">{{ archive.battery?.model }}</n-descriptions-item>
        <n-descriptions-item label="护照编号">{{ archive.passport?.passportNo }}</n-descriptions-item>
        <n-descriptions-item label="状态">{{ archive.battery?.status }}</n-descriptions-item>
        <n-descriptions-item label="评分结论">{{ archive.scoring?.conclusion || '未评分' }}</n-descriptions-item>
        <n-descriptions-item label="风险等级">{{ archive.scoring?.riskLevel || '-' }}</n-descriptions-item>
      </n-descriptions>

      <n-divider />

      <h4>工单记录</h4>
      <n-data-table :columns="woColumns" :data="archive.workOrders || []" :bordered="false" size="small" />

      <n-divider />

      <h4>生命周期事件</h4>
      <n-timeline>
        <n-timeline-item v-for="e in (archive.lifecycleEvents || []).slice(0, 10)" :key="e.time"
          :title="e.type" :content="e.payload" :time="e.time" />
      </n-timeline>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { NCard, NAlert, NSpace, NInput, NSelect, NButton, NDescriptions, NDescriptionsItem, NDivider, NDataTable, NTimeline, NTimelineItem, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import request from '@/api/request'

const message = useMessage()
const batteryId = ref<string | null>(null)
const scene = ref('export')
const loading = ref(false)
const archive = ref<any>(null)

const sceneOptions = [
  { label: '出库', value: 'export' },
  { label: '审计', value: 'audit' },
  { label: '售后', value: 'after-sales' },
]

const woColumns: DataTableColumns<any> = [
  { title: '类型', key: 'type', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '负责人', key: 'assignee', width: 100 },
  { title: '结果', key: 'result' },
]

async function preview() {
  if (!batteryId.value) return
  loading.value = true
  try {
    const res = await request.get(`/export/battery/${batteryId.value}/archive`)
    archive.value = (res as any).data
  } catch (e: any) {
    archive.value = null
    message.error('预览失败: ' + (e?.message || '未知错误'))
  }
  finally { loading.value = false }
}

function download() {
  if (!archive.value) return
  const blob = new Blob([JSON.stringify(archive.value, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `passport-${batteryId.value}-${scene.value}.json`
  a.click()
  URL.revokeObjectURL(url)
}

async function downloadText() {
  if (!batteryId.value) return
  try {
    const token = localStorage.getItem('token')
    const res = await fetch(`/api/export/battery/${batteryId.value}/text`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const blob = await res.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `passport-${batteryId.value}.txt`
    a.click()
    URL.revokeObjectURL(url)
  } catch (e: any) {
    message.error('下载失败: ' + (e?.message || '未知错误'))
  }
}

async function downloadCsv() {
  try {
    const token = localStorage.getItem('token')
    const res = await fetch('/api/export/all/csv', {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const blob = await res.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'batteries-export.csv'
    a.click()
    URL.revokeObjectURL(url)
  } catch (e: any) {
    message.error('下载失败: ' + (e?.message || '未知错误'))
  }
}
</script>
