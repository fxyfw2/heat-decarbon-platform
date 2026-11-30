import { http } from '@/api/request'
import type { PageResult } from '@/types/api'
import type {
  AlarmCount,
  AlarmPageQuery,
  AlarmRecord,
  AlarmStats,
  AlarmSuppressPayload,
  AlarmSuppressQuery,
  AlarmSuppressRecord
} from '@/types/alarm'

/**
 * 顶部铃铛的未处理告警数。静默请求：失败不弹提示，由调用方回退为 0。
 */
export function getUnprocessedAlarmCount(): Promise<AlarmCount> {
  return http.get<AlarmCount>('/alarm/unprocessed-count', undefined, { silent: true })
}

/**
 * 六项统计卡。
 */
export function getAlarmStats(): Promise<AlarmStats> {
  return http.get<AlarmStats>('/alarm/stats')
}

/**
 * 实时告警：未处理或处理中，且未被生效期内的抑制规则覆盖。
 */
export function getRealtimeAlarms(params: AlarmPageQuery): Promise<PageResult<AlarmRecord>> {
  return http.get<PageResult<AlarmRecord>>('/alarm/realtime', { ...params })
}

/**
 * 历史告警：全部记录，含已处理、已忽略与已抑制。
 */
export function getHistoryAlarms(params: AlarmPageQuery): Promise<PageResult<AlarmRecord>> {
  return http.get<PageResult<AlarmRecord>>('/alarm/history', { ...params })
}

export function confirmAlarm(id: number): Promise<AlarmRecord> {
  return http.post<AlarmRecord>(`/alarm/${id}/confirm`)
}

export function ignoreAlarm(id: number, remark: string): Promise<AlarmRecord> {
  return http.post<AlarmRecord>(`/alarm/${id}/ignore`, { remark })
}

export function getAlarmSuppressions(params: AlarmSuppressQuery): Promise<PageResult<AlarmSuppressRecord>> {
  return http.get<PageResult<AlarmSuppressRecord>>('/alarm/suppress', { ...params })
}

export function createAlarmSuppression(data: AlarmSuppressPayload): Promise<AlarmSuppressRecord> {
  return http.post<AlarmSuppressRecord>('/alarm/suppress', data)
}

export function cancelAlarmSuppression(id: number): Promise<void> {
  return http.post<void>(`/alarm/suppress/${id}/cancel`)
}
