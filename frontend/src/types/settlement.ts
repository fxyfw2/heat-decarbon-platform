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
  pumpFee: number
  fee: number
}

export interface SettlementHeatPump {
  areaScope: string
  heatSupplyGj: number
  rows: SettlementHeatPumpTier[]
  pumpFee: number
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
  settlementType: 'RANGE' | 'MONTH'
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

export type SettlementStatus = 'DRAFT' | 'OFFICIAL' | 'SENT'

/**
 * 正式结算单：元信息 + 生成时固化的版面快照。
 */
export interface SettlementDocument {
  id: number
  periodMonth: string
  status: SettlementStatus
  statusLabel: string
  generatedTime: string
  emailSentTime: string | null
  remark: string | null
  sheet: SettlementPreview
}

/**
 * 历史结算单列表行，与后端 SettlementListItemVO 对应。
 */
export interface SettlementListItem {
  id: number
  settlementNo: string
  periodMonth: string
  periodStart: string
  periodEnd: string
  projectName: string
  totalIncome: number
  ownerShare: number
  investorShare: number
  totalSavingTce: number
  totalReductionTco2: number
  status: SettlementStatus
  statusLabel: string
  generatedTime: string
  emailSentTime: string | null
  remark: string | null
}

/**
 * 历史结算单查询条件。
 */
export interface SettlementListQuery {
  month?: string
  pageNum: number
  pageSize: number
}

/**
 * 邮件发送结果，与后端 SettlementSendResultVO 对应。
 */
export interface SettlementSendResult {
  settlementId: number
  settlementNo: string
  success: boolean
  receiverCount: number
  receivers: string[]
  invalidReceivers: string[]
  sendTime: string
  failReason: string | null
  emailSentTime: string | null
}
