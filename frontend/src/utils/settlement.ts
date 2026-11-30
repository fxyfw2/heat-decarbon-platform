import dayjs from 'dayjs'

/** 与后端 SettlementServiceImpl 的区间上限保持一致，后端仍是最终校验方。 */
export const SETTLEMENT_MAX_DAYS = 366

/**
 * 校验试算区间；返回需要提示的文案，通过时返回 null。
 */
export function validateSettlementRange(
  startDate: string | null | undefined,
  endDate: string | null | undefined
): string | null {
  if (!startDate || !endDate) {
    return '请选择结算周期'
  }
  const start = dayjs(startDate)
  const end = dayjs(endDate)
  if (start.isAfter(end)) {
    return '开始日期不能晚于结束日期'
  }
  if (end.diff(start, 'day') + 1 > SETTLEMENT_MAX_DAYS) {
    return `试算区间不能超过 ${SETTLEMENT_MAX_DAYS} 天`
  }
  return null
}

function formatNumber(
  value: number | null | undefined,
  digits: number,
  group: boolean
): string {
  const numeric = Number(value ?? 0)
  if (!Number.isFinite(numeric)) {
    return '0'
  }
  return numeric.toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits,
    useGrouping: group
  })
}

/**
 * 金额保留两位小数并加千分位。
 */
export function formatSettlementAmount(value: number | null | undefined): string {
  return formatNumber(value, 2, true)
}

/**
 * 电量、热量与汽量保留两位小数并加千分位。
 */
export function formatSettlementQuantity(value: number | null | undefined, digits = 2): string {
  return formatNumber(value, digits, true)
}

/**
 * 标煤与减碳量按原型单据保留两位小数；后端仍返回四位小数，避免汇总多次舍入。
 */
export function formatSettlementIndicator(value: number | null | undefined): string {
  return formatNumber(value, 2, true)
}

/**
 * 电价保留四位小数，与电价配置页一致。
 */
export function formatSettlementPrice(value: number | null | undefined): string {
  return formatNumber(value, 4, false)
}

/**
 * 损耗比例按百分数展示，保留两位小数。
 */
export function formatSettlementPercent(value: number | null | undefined): string {
  return `${formatNumber(Number(value ?? 0) * 100, 2, false)}%`
}

/**
 * 单据日期统一显示为 yyyy/MM/dd。
 */
export function formatSettlementDate(value: string | null | undefined): string {
  return value ? dayjs(value).format('YYYY/MM/DD') : '—'
}

/**
 * 负值标红；0 与正数不标。
 */
export function isNegativeAmount(value: number | null | undefined): boolean {
  return Number(value ?? 0) < 0
}
