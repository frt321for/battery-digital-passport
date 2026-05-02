<template>
  <div>
    <n-page-header title="电池包详情" @back="router.back()" />
    <n-grid :cols="3" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="基本信息">
          <n-descriptions :column="1" label-placement="left" bordered size="small">
            <n-descriptions-item label="编号">BAT-2026-0001</n-descriptions-item>
            <n-descriptions-item label="型号">LFP-355Ah</n-descriptions-item>
            <n-descriptions-item label="批次">BATCH-001</n-descriptions-item>
            <n-descriptions-item label="来源">某新能源车企</n-descriptions-item>
            <n-descriptions-item label="状态">
              <n-tag type="info" size="small">已入库</n-tag>
            </n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
      <n-gi :span="2">
        <n-card title="数字护照">
          <n-descriptions :column="2" label-placement="left" bordered size="small">
            <n-descriptions-item label="护照编号">PP-2026-0001</n-descriptions-item>
            <n-descriptions-item label="版本">v1</n-descriptions-item>
            <n-descriptions-item label="额定容量">355 Ah</n-descriptions-item>
            <n-descriptions-item label="外观状态">良好</n-descriptions-item>
          </n-descriptions>
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="生命周期事件" style="margin-top: 16px;">
      <n-timeline>
        <n-timeline-item type="success" title="入库登记" content="电池包完成入库登记，绑定护照" time="2026-04-20 10:30" />
        <n-timeline-item type="info" title="护照初始化" content="数字护照 v1 创建" time="2026-04-20 10:30" />
      </n-timeline>
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NDescriptions, NDescriptionsItem, NTag, NTimeline, NTimelineItem } from 'naive-ui'

const router = useRouter()
</script>
