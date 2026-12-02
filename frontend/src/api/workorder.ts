import { http } from '@/api/request'
import type { DeviceOption } from '@/types/device'
import type {
  WorkOrderBoardQuery,
  WorkOrderCreatePayload,
  WorkOrderRecord,
  WorkOrderStats
} from '@/types/workorder'

/**
 * 看板工单：按来源筛选返回全部工单，前端按状态分列。
 */
export function getWorkOrderBoard(params: WorkOrderBoardQuery = {}): Promise<WorkOrderRecord[]> {
  return http.get<WorkOrderRecord[]>('/workorder/kanban', { ...params })
}

/**
 * 四项统计：本月工单数、闭环率、平均处理时长与未闭环超时数。
 */
export function getWorkOrderStats(): Promise<WorkOrderStats> {
  return http.get<WorkOrderStats>('/workorder/stats')
}

/**
 * 手动建单可选的设备下拉。
 */
export function getWorkOrderDevices(): Promise<DeviceOption[]> {
  return http.get<DeviceOption[]>('/workorder/devices')
}

/**
 * 手动建单：服务端固定来源为手动、初始状态为待接单。
 */
export function createWorkOrder(data: WorkOrderCreatePayload): Promise<WorkOrderRecord> {
  return http.post<WorkOrderRecord>('/workorder', data)
}
