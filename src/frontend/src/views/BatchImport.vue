<template>
  <div>
    <n-card title="批量导入电池包">
      <n-alert type="info" style="margin-bottom: 16px;">
        上传 CSV 文件批量导入电池包数据。文件格式：code, model, source, ratedCapacityAh（首行为表头）
      </n-alert>

      <n-space vertical>
        <div>
          <input ref="fileInputRef" type="file" accept=".csv" style="display:none" @change="onFileChange" />
          <n-button @click="fileInputRef?.click()">选择 CSV 文件</n-button>
          <span v-if="selectedFile" style="margin-left: 8px; color: #18a058;">{{ selectedFile.name }}</span>
        </div>

        <n-form label-placement="left" label-width="80">
          <n-form-item label="目标批次">
            <n-select
              v-model:value="batchId"
              :options="batchOptions"
              placeholder="选择批次"
              filterable
              :loading="batchLoading"
            />
          </n-form-item>
        </n-form>

        <n-button type="primary" :loading="importing" :disabled="!selectedFile || !batchId" @click="startImport">
          开始导入
        </n-button>
      </n-space>
    </n-card>

    <n-card v-if="importResult" title="导入结果" style="margin-top: 16px;">
      <n-descriptions :column="2" label-placement="left" bordered size="small">
        <n-descriptions-item label="成功数量">{{ importResult.success }}</n-descriptions-item>
        <n-descriptions-item label="失败数量">{{ importResult.failed }}</n-descriptions-item>
      </n-descriptions>
      <n-alert v-if="importResult.errors?.length" type="warning" style="margin-top: 12px;">
        <div v-for="(err, i) in importResult.errors" :key="i" style="font-size: 12px;">{{ err }}</div>
      </n-alert>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  NCard, NAlert, NSpace, NButton, NForm, NFormItem,
  NSelect, NDescriptions, NDescriptionsItem, useMessage
} from 'naive-ui'

import { batchApi } from '@/api/battery'
import request from '@/api/request'

const message = useMessage()
const batchId = ref<number | null>(null)
const batchOptions = ref<{ label: string; value: number }[]>([])
const batchLoading = ref(false)
const selectedFile = ref<File | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)
const importing = ref(false)
const importResult = ref<{ success: number; failed: number; errors: string[] } | null>(null)

function onFileChange(e: Event) {
  const input = e.target as HTMLInputElement
  if (input.files && input.files.length > 0) {
    selectedFile.value = input.files[0]
    importResult.value = null
  }
}

async function startImport() {
  if (!selectedFile.value || !batchId.value) return
  importing.value = true
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    formData.append('batchId', String(batchId.value))
    const res = await request.post('/batches/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    importResult.value = (res as any).data
    message.success(`导入完成: 成功 ${importResult.value?.success || 0} 条`)
  } catch (e: any) {
    message.error('导入失败: ' + (e?.message || '未知错误'))
  } finally {
    importing.value = false
  }
}

onMounted(async () => {
  batchLoading.value = true
  try {
    const res = await batchApi.list({ size: 100 })
    batchOptions.value = res.data.content.map(b => ({ label: `${b.name} (${b.id})`, value: b.id }))
  } catch (e: any) {
    message.error('加载批次列表失败: ' + (e?.message || '未知错误'))
  } finally { batchLoading.value = false }
})
</script>
