import type { DispatchViewMode, PriceTierCode } from '@/types/dispatch'

/**
 * 电价档位的界面颜色，用于当前电价档徽标；档位文案取自接口 label，前端不再重复维护。
 */
export const PRICE_TIER_COLORS: Record<PriceTierCode, string> = {
  SHARP: '#f04438',
  PEAK: '#f79009',
  FLAT: '#2f6bff',
  VALLEY: '#17b26a',
  DEEP_VALLEY: '#0e9384'
}

/**
 * 图表右上角视图切换，按钮文案以原型图为准。
 */
export const DISPATCH_VIEW_OPTIONS: Array<{ label: string; value: DispatchViewMode }> = [
  { label: '热负荷预测', value: 'FORECAST' },
  { label: '实测对比', value: 'ACTUAL' }
]

/**
 * 图表配色：预测蓝、实测橙、电价绿，与状态色区分。
 */
export const DISPATCH_CHART_COLORS = {
  forecast: '#2f6bff',
  forecastFillFrom: 'rgba(47, 107, 255, 0.30)',
  forecastFillTo: 'rgba(47, 107, 255, 0.02)',
  actual: '#f79009',
  actualFillFrom: 'rgba(247, 144, 9, 0.22)',
  actualFillTo: 'rgba(247, 144, 9, 0.02)',
  price: '#12b76a',
  axisLabel: '#667085',
  splitLine: '#f0f2f5'
} as const
