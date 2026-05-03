<template>
  <n-card title="QR 码绑定">
    <n-space vertical>
      <n-form label-placement="left" label-width="80">
        <n-form-item label="电池包ID">
          <n-input v-model:value="batteryId" placeholder="输入电池包 ID" style="width: 200px;" />
        </n-form-item>
        <n-form-item label="QR 码值">
          <n-input v-model:value="qrCode" placeholder="扫描或输入 QR 码内容" style="width: 300px;" />
        </n-form-item>
      </n-form>
      <n-button type="primary" :loading="binding" :disabled="!batteryId || !qrCode" @click="handleBind">
        绑定
      </n-button>
      <n-alert v-if="bindResult" :type="bindResult.success ? 'success' : 'error'" style="margin-top: 12px;">
        {{ bindResult.message }}
      </n-alert>
    </n-space>
  </n-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { NCard, NSpace, NForm, NFormItem, NInput, NButton, NAlert, useMessage } from 'naive-ui'
import request from '@/api/request'

const message = useMessage()
const batteryId = ref('')
const qrCode = ref('')
const binding = ref(false)
const bindResult = ref<{ success: boolean; message: string } | null>(null)

async function handleBind() {
  if (!batteryId.value || !qrCode.value) return
  binding.value = true
  bindResult.value = null
  try {
    await request.post(`/batteries/${batteryId.value}/bind-qr`, { qrCode: qrCode.value })
    bindResult.value = { success: true, message: 'QR 码绑定成功' }
    message.success('绑定成功')
  } catch (e: any) {
    bindResult.value = { success: false, message: e?.message || '绑定失败' }
  } finally {
    binding.value = false
  }
}
</script>
