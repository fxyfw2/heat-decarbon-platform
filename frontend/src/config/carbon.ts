/**
 * 能效碳排页的图表配色与固定文案。
 * 数值与阈值由后端下发，前端不复制业务口径。
 */
export const CARBON_CHART_COLORS = {
  heat: '#2f6bff',
  reduction: '#f79009',
  actual: '#2f6bff',
  industryAvg: '#98a2b3',
  industryAdvanced: '#12b76a',
  baseEmission: '#98a2b3',
  actualEmission: '#f04438',
  radarActual: '#2f6bff',
  radarTarget: '#f79009'
} as const

export const CARBON_SECTION_TITLES = {
  trend: '月度供热量与减碳量趋势',
  efficiency: '系统能效对标（12 个月）',
  radar: '当月四维雷达',
  emission: '基准排放与实际排放对比'
} as const
