<template>
  <div>
    <n-page-header title="工单详情" @back="router.back()" />

    <n-grid :cols="2" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="工单信息">
          <n-descriptions :column="1" label-placement="left" bordered size="small">
            <n-descriptions-item label="工单ID">{{ order?.id }}</n-descriptions-item>
            <n-descriptions-item label="类型">
              <n-tag :type="typeTagType" size="small">{{ typeLabel }}</n-tag>
            </n-descriptions-item>
            <n-descriptions-item label="状态">
              <n-tag :type="statusTagType" size="small">{{ statusLabel }}</n-tag>
            </n-descriptions-item>
            <n-descriptions-item label="电池包">
              <a v-if="order?.batteryId" style="color:#2080f0;cursor:pointer;" @click="router.push(`/batteries/${order.batteryId}`)">
                {{ order.batteryId }}
              </a>
              <span v-else>-</span>
            </n-descriptions-item>
            <n-descriptions-item label="负责人">{{ order?.assignee || '未分配' }}</n-descriptions-item>
            <n-descriptions-item label="描述">{{ order?.description || '-' }}</n-descriptions-item>
            <n-descriptions-item label="处理结果">{{ order?.result || '-' }}</n-descriptions-item>
            <n-descriptions-item label="创建时间">{{ formatTime(order?.createdAt) }}</n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="操作">
          <n-space vertical>
            <n-alert v-if="order?.status === 'COMPLETED'" type="success">工单已完成</n-alert>
            <n-alert v-else-if="order?.status === 'CANCELLED'" type="warning">工单已取消</n-alert>
            <n-alert v-else-if="order?.status === 'REJECTED'" type="error">工单已驳回</n-alert>

            <template v-if="order?.status === 'PENDING'">
              <n-button type="primary" block @click="handleTransition('IN_PROGRESS')">开始处理</n-button>
              <n-button type="error" block @click="handleTransition('CANCELLED')">取消工单</n-button>
            </template>

            <template v-if="order?.status === 'IN_PROGRESS'">
              <n-input v-model:value="resultText" type="textarea" placeholder="处理结果说明" :rows="3" />
              <n-button type="primary" block @click="handleTransition('REVIEW')">提交复核</n-button>
              <n-button type="success" block @click="handleTransition('COMPLETED')">直接完成</n-button>
            </template>

            <template v-if="order?.status === 'REVIEW'">
              <n-input v-model:value="resultText" type="textarea" placeholder="复核意见" :rows="3" />
              <n-button type="success" block @click="handleTransition('COMPLETED')">复核通过</n-button>
              <n-button type="error" block @click="handleTransition('REJECTED')">驳回</n-button>
            </template>

            <template v-if="order?.status === 'REJECTED'">
              <n-button type="primary" block @click="handleTransition('IN_PROGRESS')">重新处理</n-button>
              <n-button type="error" block @click="handleTransition('CANCELLED')">取消工单</n-button>
            </template>
          </n-space>
        </n-card>
      </n-gi>
    </n-grid>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  NPageHeader, NGrid, NGi, NCard, NDescriptions, NDescriptionsItem,
  NTag, NAlert, NButton, NSpace, NInput, useMessage
} from 'naive-ui'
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
const route = useRoute()
const message = useMessage()
const order = ref<WorkOrder | null>(null)
const resultText = ref('')

const typeMap: Record<string, string> = {
  REPAIR: '返修', RETEST: '复测', SEAL: '封存',
  SCRAP: '报废', EXPORT_CHECK: '出库检查', INVESTIGATION: '异常调查',
}

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  PENDING: { label: '待分派', type: 'warning' },
  IN_PROGRESS: { label: '处理中', type: 'info' },
  REVIEW: { label: '待复核', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  REJECTED: { label: '已驳回', type: 'error' },
  CANCELLED: { label: '已取消', type: 'default' },
}

const typeLabel = computed(() => order.value ? (typeMap[order.value.type] || order.value.type) : '')
const typeTagType = computed(() => 'info' as const)
const statusLabel = computed(() => order.value ? (statusMap[order.value.status]?.label || order.value.status) : '')
const statusTagType = computed(() => order.value ? (statusMap[order.value.status]?.type || 'default') : 'default')

async function loadOrder() {
  const id = Number(route.params.id)
  if (isNaN(id) || id <= 0) {
    router.replace('/workorders')
    return
  }
  try {
    const res = await request.get(`/workorders/${id}`)
    order.value = (res as any).data
  } catch (e: any) {
    message.error('工单加载失败: ' + (e?.message || '未知错误'))
    router.replace('/workorders')
  }
}

async function handleTransition(newStatus: string) {
  if (!order.value) return
  try {
    const res = await request.post(`/workorders/${order.value.id}/transition`, {
      status: newStatus,
      result: resultText.value || undefined,
    })
    order.value = (res as any).data
    resultText.value = ''
    message.success('状态更新成功')
  } catch (e: any) {
    message.error('操作失败: ' + (e?.message || '未知错误'))
  }
}

onMounted(loadOrder)
</script>
