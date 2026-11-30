import { http } from '@/api/request'
import type { ModeStatePayload } from '@/types/realtime'
import type { ModeSwitchBody, OverviewData, OverviewPeriod } from '@/types/overview'

/**
 * 查询运行总览指标。
 */
export function getOverview(period: OverviewPeriod): Promise<OverviewData> {
  return http.get<OverviewData>('/monitor/overview', { period })
}

/**
 * 查询当前运行模式，作为实时通道未连接时的兜底。
 */
export function getModeState(): Promise<ModeStatePayload> {
  return http.get<ModeStatePayload>('/monitor/mode')
}

/**
 * 切换运行模式与调节模式；成功后后端写审计日志并广播。
 */
export function switchMode(data: ModeSwitchBody): Promise<ModeStatePayload> {
  return http.post<ModeStatePayload>('/monitor/mode', data)
}
