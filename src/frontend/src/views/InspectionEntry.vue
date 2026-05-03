<template>
  <div>
    <n-card title="检测录入">
      <n-form :model="form" label-placement="left" label-width="100">
        <n-form-item label="电池包 ID">
          <n-space>
            <n-input v-model:value="form.batteryId" style="width: 200px;" @input="(v: string) => { form.batteryId = v.replace(/\D/g, '') }" />
            <n-button @click="loadRecords" :disabled="!form.batteryId">查看记录</n-button>
          </n-space>
        </n-form-item>
        <n-form-item label="检测类型">
          <n-select v-model:value="form.inspectionType" :options="typeOptions" style="width: 200px;" />
        </n-form-item>
        <n-form-item label="检测员">
          <n-input v-model:value="form.inspector" style="width: 200px;" />
        </n-form-item>
        <n-form-item label="检测项目">
          <n-input v-model:value="form.items" type="textarea" placeholder="外观检查、容量测试、内阻测试..." />
        </n-form-item>
        <n-form-item label="检测结论">
          <n-input v-model:value="form.conclusion" type="textarea" placeholder="检测结果描述" />
        </n-form-item>
        <n-form-item label="附件路径">
          <n-input v-model:value="form.attachments" placeholder="上传后自动填入" />
        </n-form-item>
        <n-form-item label="需要复测">
          <n-switch v-model:value="form.needsRetest" />
        </n-form-item>
        <n-form-item>
          <n-button type="primary" @click="handleSubmit" :loading="loading">提交检测记录</n-button>
        </n-form-item>
      </n-form>
    </n-card>

    <n-card title="历史检测记录" style="margin-top: 16px;" v-if="records.length > 0">
      <n-timeline>
        <n-timeline-item v-for="r in records" :key="r.id"
          :type="r.needsRetest ? 'warning' : 'success'"
          :title="`${r.inspectionType} - ${r.inspector}`"
          :content="r.conclusion"
          :time="r.createdAt" />
      </n-timeline>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { NCard, NForm, NFormItem, NInput, NSelect, NSwitch, NButton, NSpace, NTimeline, NTimelineItem, useMessage } from 'naive-ui'
import request from '@/api/request'

const message = useMessage()
const loading = ref(false)
const records = ref<any[]>([])

const form = reactive({
  batteryId: '',
  inspectionType: '人工检测',
  inspector: '',
  items: '',
  conclusion: '',
  attachments: '',
  needsRetest: false,
})

const typeOptions = [
  { label: '人工检测', value: '人工检测' },
  { label: '外观检查', value: '外观检查' },
  { label: '容量测试', value: '容量测试' },
  { label: '复测', value: '复测' },
]

async function handleSubmit() {
  if (!form.batteryId) return
  loading.value = true
  try {
    await request.post('/inspections', { ...form, batteryId: Number(form.batteryId) })
    message.success('检测记录提交成功')
    loadRecords()
  } catch { message.error('提交失败') }
  finally { loading.value = false }
}

async function loadRecords() {
  if (!form.batteryId) return
  try {
    const res = await request.get(`/inspections/battery/${form.batteryId}`)
    records.value = (res as any).data
  } catch { records.value = [] }
}

onMounted(() => { if (form.batteryId) loadRecords() })
</script>
