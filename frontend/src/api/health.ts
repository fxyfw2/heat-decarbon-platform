import { http } from '@/api/request'
import type { WorkOrderRecord } from '@/types/workorder'
import type {
  HealthConvertPayload,
  HealthDetail,
  HealthDeviceRecord,
  HealthScopeType,
  HealthSummary
} from '@/types/health'

/**
 * 四项统计，随设备类型筛选收窄，与列表共用同一批最新评估行。
 */
export function getHealthSummary(type?: HealthScopeType): Promise<HealthSummary> {
  return http.get<HealthSummary>('/health/summary', type ? { type } : undefined)
}

/**
 * 设备健康列表：每台设备最新一次评估，按健康分升序。
 */
export function getHealthList(type?: HealthScopeType): Promise<HealthDeviceRecord[]> {
  return http.get<HealthDeviceRecord[]>('/health/list', type ? { type } : undefined)
}

/**
 * 设备健康详情：评分构成、生效规则与最近 12 次趋势。
 */
export function getHealthDetail(deviceId: number): Promise<HealthDetail> {
  return http.get<HealthDetail>(`/health/${deviceId}/detail`)
}

/**
 * 低分设备一键转“健康预警”工单；来源与初始状态由服务端固定。
 */
export function convertHealthToWorkOrder(
  deviceId: number,
  payload: HealthConvertPayload
): Promise<WorkOrderRecord> {
  return http.post<WorkOrderRecord>(`/health/${deviceId}/convert`, payload)
}
