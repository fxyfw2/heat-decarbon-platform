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
