/**
 * 设备健康页类型编码，与后端 HealthDeviceType、dev_device_type.type_code 一致。
 */
export type HealthTypeCode = 'HEAT_PUMP' | 'BOILER' | 'CIRCULATOR' | 'WASTE_HEAT'

/**
 * 健康分分级：绿 ≥85、黄 70-85、红 <70；阈值可由后端规则调整。
 */
export type HealthBandCode = 'GREEN' | 'YELLOW' | 'RED'

/**
 * 设备类型页签值：空串表示全部。
 */
export type HealthScopeType = '' | HealthTypeCode

/**
 * 四项统计，与后端 HealthSummaryVO 对应。
 */
export interface HealthSummary {
  statDate: string | null
  averageScore: number | null
  lowScoreCount: number
  lowScoreThreshold: number
  maintenanceCount: number
  deviceTotal: number
  greenCount: number
  yellowCount: number
  redCount: number
}

/**
 * 健康列表行，与后端 HealthDeviceVO 对应。
 */
export interface HealthDeviceRecord {
  deviceId: number
  deviceCode: string
  deviceName: string
  model: string | null
  installDate: string | null
  typeCode: HealthTypeCode
  typeName: string
  location: string | null
  runStatus: string
  assessDate: string
  healthScore: number
  band: HealthBandCode
  bandLabel: string
  runningHours: number | null
  startStopCount: number | null
  efficiencyCurrent: number | null
  efficiencyRated: number | null
  efficiencyUnit: string
  remainingLifeYears: number | null
  suggestion: string | null
  degradation: string | null
  lowScoreWarning: boolean
  lowScoreThreshold: number
  openWorkOrderNo: string | null
}

/**
 * 评分构成，与后端 HealthBreakdownVO 对应。
 */
export interface HealthBreakdown {
  runtimeScore: number
  startStopScore: number
  efficiencyScore: number
  vibrationScore: number
  runtimeWeight: number
  startStopWeight: number
  efficiencyWeight: number
  vibrationWeight: number
  degradation: string | null
}

/**
 * 生效规则，与后端 HealthRuleVO 对应。
 */
export interface HealthRule {
  ruleName: string
  runtimeWeight: number
  startStopWeight: number
  efficiencyWeight: number
  vibrationWeight: number
  lowScoreThreshold: number
  remainingLifeBaseYears: number
  fallback: boolean
}

/**
 * 历史趋势点，与后端 HealthTrendVO 对应。
 */
export interface HealthTrendPoint {
  assessDate: string
  healthScore: number
  efficiencyCurrent: number | null
  remainingLifeYears: number | null
}

/**
 * 设备健康详情，与后端 HealthDetailVO 对应。
 */
export interface HealthDetail extends HealthDeviceRecord {
  vibration: number | null
  currentValue: number | null
  breakdown: HealthBreakdown | null
  rule: HealthRule
  history: HealthTrendPoint[]
}

/**
 * 健康预警转单入参；标题与描述由服务端按最新评估生成。
 */
export interface HealthConvertPayload {
  assignee: string
  priority: 'HIGH' | 'NORMAL' | 'LOW'
  deadline?: string | null
  remark?: string
}
