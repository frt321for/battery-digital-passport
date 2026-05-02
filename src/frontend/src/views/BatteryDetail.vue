<template>
  <div>
    <n-page-header title="电池包详情" @back="router.back()" />

    <n-grid :cols="3" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="基本信息">
          <n-descriptions :column="1" label-placement="left" bordered size="small">
            <n-descriptions-item label="编号">{{ battery?.code }}</n-descriptions-item>
            <n-descriptions-item label="型号">{{ battery?.model || '-' }}</n-descriptions-item>
            <n-descriptions-item label="批次">
              <a v-if="battery?.batchId" style="color:#2080f0;cursor:pointer;" @click="router.push(`/batches/${battery.batchId}`)">{{ battery.batchName }}</a>
              <span v-else>-</span>
            </n-descriptions-item>
            <n-descriptions-item label="来源">{{ battery?.source || '-' }}</n-descriptions-item>
            <n-descriptions-item label="额定容量">{{ battery?.ratedCapacityAh ? `${battery.ratedCapacityAh} Ah` : '-' }}</n-descriptions-item>
            <n-descriptions-item label="外观状态">{{ battery?.appearance || '-' }}</n-descriptions-item>
            <n-descriptions-item label="状态">
              <n-tag :type="statusType" size="small">{{ statusLabel }}</n-tag>
            </n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
      <n-gi :span="2">
        <n-card title="数字护照">
          <template #header-extra>
            <n-tag v-if="passport" :type="passport.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              v{{ passport.version }} · {{ passport.status === 'DRAFT' ? '草稿' : passport.status === 'ACTIVE' ? '生效' : '归档' }}
            </n-tag>
          </template>
          <n-descriptions :column="2" label-placement="left" bordered size="small">
            <n-descriptions-item label="护照编号">{{ passport?.passportNo || '-' }}</n-descriptions-item>
            <n-descriptions-item label="版本">v{{ passport?.version || 1 }}</n-descriptions-item>
            <n-descriptions-item label="外部编号">{{ passport?.externalRef || '未设置' }}</n-descriptions-item>
            <n-descriptions-item label="创建时间">{{ passport?.createdAt || '-' }}</n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="生命周期事件" style="margin-top: 16px;">
      <n-timeline v-if="events.length > 0">
        <n-timeline-item
          v-for="event in events"
          :key="event.id"
          :type="event.eventType.includes('REGISTERED') || event.eventType.includes('ADMITTED') ? 'success' : 'info'"
          :title="formatEventType(event.eventType)"
          :content="event.payload"
          :time="event.createdAt"
        />
      </n-timeline>
      <n-empty v-else description="暂无事件记录" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NDescriptions, NDescriptionsItem, NTag, NTimeline, NTimelineItem, NEmpty } from 'naive-ui'
import { batteryApi, passportApi, auditApi, type BatteryPack, type Passport, type LifecycleEvent } from '@/api/battery'

const router = useRouter()
const route = useRoute()
const battery = ref<BatteryPack | null>(null)
const passport = ref<Passport | null>(null)
const events = ref<LifecycleEvent[]>([])

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  ADMITTED: { label: '已入库', type: 'info' },
  PENDING_INSPECTION: { label: '待检测', type: 'warning' },
  PENDING_SCORING: { label: '待评分', type: 'warning' },
  PENDING_REPAIR: { label: '待返修', type: 'error' },
  SHIPPED: { label: '已出库', type: 'success' },
  SCRAPPED: { label: '已报废', type: 'default' },
  FROZEN: { label: '已冻结', type: 'error' },
}

const statusLabel = computed(() => battery.value ? (statusMap[battery.value.status]?.label || battery.value.status) : '')
const statusType = computed(() => battery.value ? (statusMap[battery.value.status]?.type || 'default') : 'default')

function formatEventType(type: string): string {
  const map: Record<string, string> = {
    BATTERY_REGISTERED: '注册登记',
    BATTERY_ADMITTED: '入库登记',
    PASSPORT_CREATED: '护照初始化',
    PASSPORT_UPDATED: '护照更新',
    SCORE_CALCULATED: '评分计算',
    SCORE_OVERRIDDEN: '评分覆盖',
    BATCH_FROZEN: '批次冻结',
    WORK_ORDER_CREATED: '工单创建',
    REPAIR_COMPLETED: '返修完成',
    RETEST_PASSED: '复测通过',
    BATTERY_SHIPPED: '电池出库',
  }
  return map[type] || type
}

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const res = await batteryApi.getById(id)
    battery.value = res.data
  } catch { /* ignore */ }

  try {
    const res = await passportApi.getByBatteryId(id)
    passport.value = res.data
  } catch { /* ignore */ }

  try {
    const res = await auditApi.getByBatteryId(id)
    events.value = res.data
  } catch { /* ignore */ }
})
</script>
