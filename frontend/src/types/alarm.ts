/**
 * 未处理告警计数，与后端 AlarmCountVO 对应。
 */
export interface AlarmCount {
  count: number
}

export type AlarmTypeCode = 'THRESHOLD' | 'STATE' | 'COMMUNICATION' | 'SYSTEM'

export type AlarmLevelCode = 'CRITICAL' | 'MAJOR' | 'MINOR' | 'INFO'

export type AlarmStatusCode = 'UNHANDLED' | 'PROCESSING' | 'HANDLED' | 'IGNORED'

/**
 * 告警列表行，与后端 AlarmRecordVO 对应。
 */
export interface AlarmRecord {
  id: number
  alarmNo: string
  deviceId: number
  deviceName: string
  alarmContent: string
  alarmType: AlarmTypeCode
  alarmTypeLabel: string
  alarmLevel: AlarmLevelCode
  alarmLevelLabel: string
  status: AlarmStatusCode
  statusLabel: string
  triggerValue: number | null
  thresholdValue: number | null
  alarmTime: string
  confirmTime: string | null
  handleTime: string | null
  handleRemark: string | null
  suppressed: boolean
}

/**
 * 六项统计卡，与后端 AlarmStatsVO 对应。
 */
export interface AlarmStats {
  todayHandled: number
  todayTotal: number
  todayProcessing: number
  handled: number
  total: number
  processing: number
}

/**
 * 抑制记录，与后端 AlarmSuppressVO 对应。
 */
export interface AlarmSuppressRecord {
  id: number
  deviceId: number
  deviceName: string
  alarmId: number | null
  alarmNo: string | null
  alarmContent: string | null
  scope: 'ALARM' | 'DEVICE'
  scopeLabel: string
  suppressReason: string
  effectiveStart: string
  effectiveEnd: string
  status: 'ACTIVE' | 'EXPIRED' | 'CANCELLED'
  statusLabel: string
  operatorName: string
  cancellable: boolean
  createTime: string
}

/**
 * 告警分页查询条件；空字符串在 API 层转换为 undefined，不参与后端绑定。
 */
export interface AlarmPageQuery {
  pageNum: number
  pageSize: number
  deviceName?: string
  alarmType?: AlarmTypeCode
  alarmLevel?: AlarmLevelCode
  startDate?: string
  endDate?: string
}

export interface AlarmSuppressQuery {
  pageNum: number
  pageSize: number
  deviceName?: string
}

/**
 * 新增抑制请求：alarmId 与 deviceId 至少一个，alarmId 优先。
 */
export interface AlarmSuppressPayload {
  alarmId?: number
  deviceId?: number
  suppressReason: string
  effectiveStart: string
  effectiveEnd: string
}
