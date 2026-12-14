/**
 * 能效碳排页数据类型，字段与 `CarbonYearlyVO` / `CarbonMonthPointVO` /
 * `CarbonBenchmarkVO` 一一对应；无数据月份的数值为 `null`，前端绘制断点而不是 0。
 */
export interface CarbonYearly {
  year: number
  monthCount: number
  startMonth: string | null
  endMonth: string | null
  heatGj: number
  reductionT: number
  systemCop: number | null
  wasteHeatGj: number
  reductionTargetT: number | null
  reductionCompletionRate: number | null
}

export interface CarbonMonthPoint {
  month: string
  hasData: boolean
  heatGj: number | null
  reductionT: number | null
  baseEmission: number | null
  actualEmission: number | null
  systemCop: number | null
  industryAvgCop: number | null
  industryAdvancedCop: number | null
  wasteHeatGj: number | null
}

export interface CarbonTrend {
  year: number
  months: CarbonMonthPoint[]
}

export interface CarbonRadarDimension {
  code: string
  label: string
  unit: string
  actual: number | null
  target: number | null
}

export interface CarbonRadar {
  month: string | null
  dimensions: CarbonRadarDimension[]
}

export interface CarbonBenchmark {
  year: number
  benchmarkYear: number | null
  months: CarbonMonthPoint[]
  radar: CarbonRadar
}
