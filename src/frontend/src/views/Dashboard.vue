<template>
  <div class="dashboard">
    <n-grid :cols="4" :x-gap="16" :y-gap="16">
      <n-gi>
        <n-card>
          <n-statistic label="电池包总数" :value="1280">
            <template #prefix>
              <n-icon color="#2080F0"><BatteryChargingOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="风险资产" :value="23" value-style="color: #e8800c;">
            <template #prefix>
              <n-icon color="#e8800c"><WarningOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="冻结批次" :value="3" value-style="color: #d03050;">
            <template #prefix>
              <n-icon color="#d03050"><SnowOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card>
          <n-statistic label="待处理工单" :value="15">
            <template #prefix>
              <n-icon color="#18a058"><ClipboardOutline /></n-icon>
            </template>
          </n-statistic>
        </n-card>
      </n-gi>
    </n-grid>

    <n-grid :cols="2" :x-gap="16" style="margin-top: 16px;">
      <n-gi>
        <n-card title="库存状态分布">
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
            图表区域 — 待接入数据
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card title="出库趋势">
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #999;">
            图表区域 — 待接入数据
          </div>
        </n-card>
      </n-gi>
    </n-grid>
  </div>
</template>

<script setup lang="ts">
import { NGrid, NGi, NCard, NStatistic, NIcon } from 'naive-ui'
import {
  BatteryChargingOutline,
  WarningOutline,
  SnowOutline,
  ClipboardOutline,
} from '@vicons/ionicons5'
</script>
