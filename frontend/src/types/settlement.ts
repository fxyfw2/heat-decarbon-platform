/**
 * 账单结算相关类型，与后端 SettlementPreviewVO 及明细 VO 对应。
 */

export type SettlementTierCode = 'SHARP' | 'PEAK' | 'FLAT' | 'VALLEY' | 'DEEP_VALLEY' | 'TOTAL'

export interface SettlementSummary {
  totalIncome: number
  ownerShare: number
  investorShare: number
  totalSavingTce: number
  totalReductionTco2: number
}

export interface SettlementHeatPumpTier {
  tier: SettlementTierCode
  tierLabel: string
  heatPumpEnergy: number
  pumpEnergy: number
  fee: number
}

export interface SettlementHeatPump {
  areaScope: string
  heatSupplyGj: number
  rows: SettlementHeatPumpTier[]
  savingIncome: number
  formulaDesc: string
}

export interface SettlementBoilerTier {
  tier: SettlementTierCode
  tierLabel: string
  energy: number
  fee: number
}

export interface SettlementBoiler {
  areaScope: string
  steamOutputT: number
  rows: SettlementBoilerTier[]
  savingIncome: number
  coefficientDesc: string
  formulaDesc: string
}

export interface SettlementPipe {
  areaScope: string
  producedSteamT: number
  usedSteamT: number
  lossBefore: number
  lossAfter: number
  steamPrice: number
  savedSteamT: number
  savingIncome: number
  formulaDesc: string
}

export interface SettlementPriceDay {
  date: string
  sharpPrice: number
  peakPrice: number
  flatPrice: number
  valleyPrice: number
  deepValleyPrice: number
}

/**
 * 结算单试算结果；试算不落库。
 */
export interface SettlementPreview {
  projectName: string
  settlementNo: string
  settlementType: 'RANGE'
  sheetTitle: string
  periodStart: string
  periodEnd: string
  periodLabel: string
  summary: SettlementSummary
  heatPump: SettlementHeatPump
  boiler: SettlementBoiler
  pipe: SettlementPipe
  priceNotes: SettlementPriceDay[]
}
