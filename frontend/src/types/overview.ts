import type { AdjustModeCode, RunModeCode } from './realtime'

/**
 * 总览统计周期，与后端 OverviewPeriod 一致。
 */
export type OverviewPeriod = 'DAY' | 'MONTH' | 'YEAR'

export interface OverviewSaving {
  totalTce: number
  heatPumpTce: number
  boilerTce: number
  pipeTce: number
}

export interface OverviewCarbon {
  totalT: number
  heatPumpT: number
  boilerT: number
  pipeT: number
}

export interface OverviewRevenue {
  totalWan: number
  heatPumpWan: number
  boilerWan: number
  pipeWan: number
}

export interface OverviewEfficiency {
  scop: number
  scopBaseline: number
  scopIndustryAvg: number | null
  scopIndustryAdvanced: number | null
  heatPumpCop: number
  heatPumpCopIndustryAvg: number | null
  heatPumpCopIndustryAdvanced: number | null
  boilerEfficiency: number | null
  boilerEfficiencyIndustryAvg: number | null
  boilerEfficiencyIndustryAdvanced: number | null
  heatPumpPowerKw: number
  boilerPowerKw: number
  benchmarkYear: number | null
  healthAssessDate: string | null
}

/**
 * 运行总览指标响应，与后端 OverviewVO 对应。
 */
export interface OverviewData {
  period: OverviewPeriod
  periodLabel: string
  startDate: string
  endDate: string
  anchorDate: string
  saving: OverviewSaving
  carbon: OverviewCarbon
  revenue: OverviewRevenue
  efficiency: OverviewEfficiency
}

/**
 * 模式切换请求体。
 */
export interface ModeSwitchBody {
  runMode: RunModeCode
  adjustMode: AdjustModeCode
}
