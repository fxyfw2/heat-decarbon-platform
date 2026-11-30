/**
 * 优化调度页数据类型。
 */

/** 分时电价档位编码，与后端 PriceTier 枚举一致。 */
export type PriceTierCode = 'SHARP' | 'PEAK' | 'FLAT' | 'VALLEY' | 'DEEP_VALLEY'

/** 负荷曲线视图：预测或实测对比。 */
export type DispatchViewMode = 'FORECAST' | 'ACTUAL'

export interface DispatchIndicators {
  forecastDate: string
  hasForecast: boolean
  predictedHeatMwh: number | null
  expectedSavingYuan: number | null
  priceTier: PriceTierCode | null
  priceTierLabel: string | null
  currentPrice: number | null
  priceEffectiveDate: string | null
  storageChargePct: number | null
  storageCapacityGj: number | null
  storageHeatGj: number | null
  forecastGeneratedAt: string | null
}

export interface LoadPoint {
  time: string
  loadMw: number | null
}

export interface PricePoint {
  time: string
  priceTier: PriceTierCode
  priceTierLabel: string
  price: number
}

export interface LoadForecastData {
  date: string
  hasForecast: boolean
  hasActual: boolean
  modelVersion: string | null
  generatedAt: string | null
  forecast: LoadPoint[]
  actual: LoadPoint[]
  prices: PricePoint[]
}

/** 调度策略类型编码，与后端 DispatchStrategyType 枚举一致。 */
export type DispatchStrategyTypeCode =
  | 'VALLEY_STORAGE'
  | 'PEAK_RELEASE'
  | 'HEAT_PUMP_FIRST'
  | 'BOILER_STOP'
  | 'WASTE_HEAT_MAX'
  | 'JOINT_OPERATION'

/** 调度策略状态编码，与后端 DispatchStrategyStatus 枚举一致。 */
export type DispatchStrategyStatusCode = 'PENDING' | 'ISSUED' | 'EXECUTED' | 'CANCELLED'

/** 回看结论编码，与后端 ForecastReviewConclusion 枚举一致。 */
export type ReviewConclusionCode = 'TRUSTED' | 'DOUBTFUL' | 'UNTRUSTED'

export interface StrategyIssue {
  id: number
  issueType: 'SINGLE' | 'ALL'
  issueTypeLabel: string
  issueBy: number | null
  issueByName: string
  issueTime: string
  result: 'SUCCESS' | 'FAIL'
  resultLabel: string
  message: string | null
}

export interface DispatchStrategy {
  id: number
  strategyDate: string
  periodStart: string
  periodEnd: string
  periodLabel: string
  strategyType: DispatchStrategyTypeCode
  strategyName: string
  deviceTags: string[]
  expectedBenefit: number
  status: DispatchStrategyStatusCode
  statusLabel: string
  sortNo: number
  remark: string | null
  latestIssue: StrategyIssue | null
}

export interface DispatchStrategyList {
  date: string
  hasForecast: boolean
  total: number
  pendingCount: number
  issuedCount: number
  strategies: DispatchStrategy[]
}

export interface StrategyIssueResult {
  strategyId: number
  strategyName: string
  issueId: number | null
  issueType: string | null
  issueTypeLabel: string | null
  issueBy: number | null
  issueByName: string | null
  issueTime: string | null
  result: 'SUCCESS' | 'FAIL'
  resultLabel: string
  message: string | null
  alreadyIssued: boolean
}

export interface StrategyIssueBatch {
  issuedCount: number
  skippedCount: number
  total: number
  message: string
  records: StrategyIssueResult[]
}

export interface ForecastReview {
  reviewDate: string
  hasData: boolean
  predictedHeatGj: number | null
  actualHeatGj: number | null
  deviationRate: number | null
  deviationPercent: number | null
  conclusion: ReviewConclusionCode | null
  conclusionLabel: string | null
  threshold: number | null
  thresholdPercent: number | null
  generatedAt: string | null
  remark: string | null
}
