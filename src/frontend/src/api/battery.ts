import request from './request'

export interface BatteryPack {
  id: number
  code: string
  qrCode: string | null
  source: string | null
  batchId: number | null
  batchName: string | null
  model: string | null
  ratedCapacityAh: number | null
  appearance: string | null
  status: string
  admittedAt: string | null
  createdAt: string
}

export interface Batch {
  id: number
  name: string
  source: string | null
  riskTag: string | null
  frozen: boolean
  frozenReason: string | null
  createdAt: string
}

export interface Passport {
  id: number
  batteryId: number
  passportNo: string
  version: number
  status: string
  externalRef: string | null
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface LifecycleEvent {
  id: number
  eventType: string
  payload: string
  operator: string
  createdAt: string
}

// Battery APIs
export const batteryApi = {
  list: (params?: Record<string, any>) =>
    request.get<any, { data: PageResponse<BatteryPack> }>('/batteries', { params }),

  getById: (id: number) =>
    request.get<any, { data: BatteryPack }>(`/batteries/${id}`),

  create: (data: Record<string, any>) =>
    request.post<any, { data: BatteryPack }>('/batteries', data),

  updateStatus: (id: number, status: string) =>
    request.put<any, { data: BatteryPack }>(`/batteries/${id}/status`, null, { params: { status } }),
}

// Batch APIs
export const batchApi = {
  list: (params?: Record<string, any>) =>
    request.get<any, { data: PageResponse<Batch> }>('/batches', { params }),

  getById: (id: number) =>
    request.get<any, { data: Batch }>(`/batches/${id}`),

  create: (data: Record<string, any>) =>
    request.post<any, { data: Batch }>('/batches', data),

  freeze: (id: number, reason: string) =>
    request.post<any, { data: null }>(`/batches/${id}/freeze`, null, { params: { reason } }),

  unfreeze: (id: number) =>
    request.post<any, { data: null }>(`/batches/${id}/unfreeze`),
}

// Passport APIs
export const passportApi = {
  getByBatteryId: (batteryId: number) =>
    request.get<any, { data: Passport }>(`/passports/by-battery/${batteryId}`),

  updateExternalRef: (batteryId: number, data: Record<string, any>) =>
    request.put<any, { data: Passport }>(`/passports/${batteryId}/external-ref`, data),

  activate: (batteryId: number) =>
    request.post<any, { data: Passport }>(`/passports/${batteryId}/activate`),
}

// Audit APIs
export const auditApi = {
  getByBatteryId: (batteryId: number) =>
    request.get<any, { data: LifecycleEvent[] }>(`/audit/battery/${batteryId}`),
}
