import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/views/Layout.vue'),
      children: [
        {
          path: '',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard.vue'),
        },
        {
          path: 'batteries',
          name: 'BatteryList',
          component: () => import('@/views/BatteryList.vue'),
        },
        {
          path: 'batteries/:id',
          name: 'BatteryDetail',
          component: () => import('@/views/BatteryDetail.vue'),
        },
        {
          path: 'batches',
          name: 'BatchList',
          component: () => import('@/views/BatchList.vue'),
        },
        {
          path: 'batches/:id',
          name: 'BatchDetail',
          component: () => import('@/views/BatchDetail.vue'),
        },
        {
          path: 'scoring-rules',
          name: 'ScoringRules',
          component: () => import('@/views/ScoringRules.vue'),
        },
        {
          path: 'workorders',
          name: 'WorkOrderList',
          component: () => import('@/views/WorkOrderList.vue'),
        },
        {
          path: 'ai-report',
          name: 'AiReport',
          component: () => import('@/views/AiReport.vue'),
        },
        {
          path: 'inspection',
          name: 'InspectionEntry',
          component: () => import('@/views/InspectionEntry.vue'),
        },
        {
          path: 'passport-export',
          name: 'PassportExport',
          component: () => import('@/views/PassportExport.vue'),
        },
      ],
    },
  ],
})

export default router
