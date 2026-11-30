import { http } from '@/api/request'
import type { AlarmCount } from '@/types/alarm'

/**
 * 顶部铃铛的未处理告警数。静默请求：失败不弹提示，由调用方回退为 0。
 */
export function getUnprocessedAlarmCount(): Promise<AlarmCount> {
  return http.get<AlarmCount>('/alarm/unprocessed-count', undefined, { silent: true })
}
