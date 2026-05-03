<template>
  <n-upload
    :action="uploadUrl"
    :headers="{}"
    :data="uploadData"
    :max="5"
    accept=".jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.xls,.xlsx,.csv,.txt"
    :custom-request="handleUpload"
    list-type="image"
    @finish="handleFinish"
    @error="handleError"
  >
    <n-button>上传附件</n-button>
    <template #tip>
      <div style="font-size: 12px; color: #999;">
        支持 jpg/png/gif/pdf/doc/xls/csv/txt，单文件最大 20MB
      </div>
    </template>
  </n-upload>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { NUpload, NButton, useMessage } from 'naive-ui'
import type { UploadCustomRequestOptions } from 'naive-ui'
import request from '@/api/request'

const props = defineProps<{
  batteryId: number
}>()

const emit = defineEmits<{
  uploaded: [path: string]
}>()

const message = useMessage()
const uploadUrl = '/api/files/upload'
const uploadData = computed(() => ({ batteryId: String(props.batteryId) }))

async function handleUpload({ file, onFinish, onError }: UploadCustomRequestOptions) {
  try {
    const formData = new FormData()
    formData.append('file', file.file as File)
    formData.append('batteryId', String(props.batteryId))
    const res = await request.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    const path = (res as any).data?.path
    if (path) {
      emit('uploaded', path)
      onFinish()
    } else {
      onError()
    }
  } catch (e: any) {
    message.error('上传失败: ' + (e?.message || '未知错误'))
    onError()
  }
}

function handleFinish() {
  message.success('文件上传成功')
}

function handleError() {
  // already handled in handleUpload
}
</script>
