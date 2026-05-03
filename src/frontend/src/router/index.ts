import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
    },
    {
      path: '/',
      component: () => import('@/views/Layout.vue'),
      meta: { requiresAuth: true },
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
          path: 'workorders/:id',
          name: 'WorkOrderDetail',
          component: () => import('@/views/WorkOrderDetail.vue'),
        },
        {
          path: 'batch-import',
          name: 'BatchImport',
          component: () => import('@/views/BatchImport.vue'),
        },
        {
          path: 'qr-bind',
          name: 'QrCodeBind',
          component: () => import('@/views/QrCodeBind.vue'),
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
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/NotFound.vue'),
    },
  ],
})

// 路由守卫：未登录跳转登录页
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
