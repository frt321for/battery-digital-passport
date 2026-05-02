<template>
  <div>
    <n-page-header title="批次详情" @back="router.back()" />
    <n-grid :cols="4" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card>
          <n-statistic label="电池总数" :value="50" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="已检测" :value="35" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="风险资产" :value="5" value-style="color: #e8800c;" />
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="冻结状态" :value="'正常'" value-style="color: #18a058;" />
        </n-card>
      </n-gi>
    </n-grid>

    <n-card title="批次内电池包" style="margin-top: 16px;">
      <n-data-table :columns="columns" :data="[]" :bordered="false" />
    </n-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { NPageHeader, NGrid, NGi, NCard, NStatistic, NDataTable } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'

const router = useRouter()

const columns: DataTableColumns<any> = [
  { title: '编号', key: 'code' },
  { title: '型号', key: 'model' },
  { title: '状态', key: 'status' },
]
</script>
