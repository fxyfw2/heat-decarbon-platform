import type { HealthBandCode, HealthScopeType } from '@/types/health'

/**
 * 健康分分级配色，与后端 HealthBand、设计文档“绿/黄/红”一致。
 */
export const HEALTH_BAND_COLORS: Record<HealthBandCode, string> = {
  GREEN: '#1fbf75',
  YELLOW: '#f79009',
  RED: '#f04438'
}

/**
 * 待维护分界，与后端 HealthRuleDefaults.MAINTENANCE_THRESHOLD 保持一致。
 */
export const HEALTH_MAINTENANCE_THRESHOLD = 85

/**
 * 设备类型页签，与后端 HealthDeviceType.tabLabel 一一对应。
 */
export const HEALTH_TYPE_TABS: Array<{ value: HealthScopeType; label: string }> = [
  { value: '', label: '全部' },
  { value: 'HEAT_PUMP', label: '热泵' },
  { value: 'BOILER', label: '锅炉' },
  { value: 'CIRCULATOR', label: '循环泵' },
  { value: 'WASTE_HEAT', label: '余热回收' }
]
