import dayjs from 'dayjs'
import type { EnergyGranularity } from '@/types/timeSharingEnergy'

/** 分析页默认展示最近 5 天，与实施规格一致。 */
export const DEFAULT_ENERGY_DAYS = 5

/** 与后端 EnergyRanges 的区间上限保持一致，后端仍是最终校验方。 */
export const GRANULARITY_LIMITS: Record<EnergyGranularity, number> = {
  HOUR: 31,
  DAY: 366,
  MONTH: 60
}

export const GRANULARITY_LABELS: Record<EnergyGranularity, string> = {
  HOUR: '时粒度',
  DAY: '日粒度',
  MONTH: '月粒度'
}

export interface EnergyRangeQuery {
  granularity: EnergyGranularity
  startDate: string
  endDate: string
}

/**
 * 默认日期区间：截止今天、向前取指定天数。
 */
export function defaultEnergyDateRange(days = DEFAULT_ENERGY_DAYS): [string, string] {
  const end = dayjs()
  return [
    end.subtract(days - 1, 'day').format('YYYY-MM-DD'),
    end.format('YYYY-MM-DD')
  ]
}

/**
 * 校验粒度与日期区间；返回需要提示的文案，通过时返回 null。
 * 分时能耗与能耗数据共用同一套上限，避免两页口径漂移。
 */
export function validateEnergyRange(query: EnergyRangeQuery): string | null {
  const start = dayjs(query.startDate)
  const end = dayjs(query.endDate)
  if (start.isAfter(end)) {
    return '开始日期不能晚于结束日期'
  }

  const limit = GRANULARITY_LIMITS[query.granularity]
  const span = query.granularity === 'MONTH'
    ? end.startOf('month').diff(start.startOf('month'), 'month') + 1
    : end.diff(start, 'day') + 1
  if (span > limit) {
    const unit = query.granularity === 'MONTH' ? '个月' : '天'
    return `${GRANULARITY_LABELS[query.granularity]}查询区间不能超过 ${limit} ${unit}`
  }
  return null
}

/**
 * 能耗数值展示：空值按 0 处理，最多保留两位小数并加千分位。
 */
export function formatEnergy(value: number | null | undefined): string {
  if (value === null || value === undefined) {
    return '0'
  }
  return Number(value).toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}
