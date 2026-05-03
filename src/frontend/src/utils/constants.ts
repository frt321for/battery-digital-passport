/** 电池状态统一映射（消除多组件重复定义） */
export const BATTERY_STATUS_MAP: Record<string, { label: string; type: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  PENDING_ADMISSION: { label: '待入库', type: 'default' },
  ADMITTED: { label: '已入库', type: 'info' },
  PENDING_INSPECTION: { label: '待检测', type: 'warning' },
  INSPECTED: { label: '已检测', type: 'info' },
  PENDING_SCORING: { label: '待评分', type: 'warning' },
  PENDING_REVIEW: { label: '待复核', type: 'warning' },
  PENDING_REPAIR: { label: '待返修', type: 'error' },
  PENDING_SEAL: { label: '待封存', type: 'warning' },
  PENDING_SCRAP: { label: '待报废', type: 'error' },
  PENDING_SHIPMENT: { label: '待出库', type: 'warning' },
  IN_PROCESS: { label: '处理中', type: 'info' },
  SHIPPED: { label: '已出库', type: 'success' },
  SCRAPPED: { label: '已报废', type: 'default' },
  SEALED: { label: '已封存', type: 'default' },
  FROZEN: { label: '已冻结', type: 'error' },
}

/** 电池状态筛选选项（完整覆盖所有状态） */
export const BATTERY_STATUS_OPTIONS = Object.entries(BATTERY_STATUS_MAP).map(([value, { label }]) => ({
  label,
  value,
}))

/** 生命周期事件类型中文映射 */
export const EVENT_TYPE_MAP: Record<string, string> = {
  BATTERY_REGISTERED: '注册登记',
  BATTERY_ADMITTED: '入库登记',
  PASSPORT_CREATED: '护照初始化',
  PASSPORT_UPDATED: '护照更新',
  SCORE_CALCULATED: '评分计算',
  SCORE_OVERRIDDEN: '评分覆盖',
  BATCH_FROZEN: '批次冻结',
  WORK_ORDER_CREATED: '工单创建',
  WORK_ORDER_COMPLETED: '工单完成',
  REPAIR_COMPLETED: '返修完成',
  RETEST_PASSED: '复测通过',
  INSPECTION_UPLOADED: '检测上传',
  BATTERY_SHIPPED: '电池出库',
}

/** 格式化事件类型 */
export function formatEventType(type: string): string {
  return EVENT_TYPE_MAP[type] || type
}

/** 友好时间格式化 */
export function formatTime(time: string | null | undefined): string {
  if (!time) return '-'
  try {
    const date = new Date(time)
    if (isNaN(date.getTime())) return time
    const now = new Date()
    const diffMs = now.getTime() - date.getTime()
    const diffMin = Math.floor(diffMs / 60000)
    const diffHour = Math.floor(diffMs / 3600000)
    const diffDay = Math.floor(diffMs / 86400000)

    if (diffMin < 1) return '刚刚'
    if (diffMin < 60) return `${diffMin} 分钟前`
    if (diffHour < 24) return `${diffHour} 小时前`
    if (diffDay < 7) return `${diffDay} 天前`

    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    const h = String(date.getHours()).padStart(2, '0')
    const min = String(date.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${d} ${h}:${min}`
  } catch {
    return time
  }
}
