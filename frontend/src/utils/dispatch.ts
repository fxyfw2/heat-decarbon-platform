/**
 * 优化调度页的数值格式化：空值与非法值统一显示“—”。
 */

function isFiniteNumber(value: number | null | undefined): value is number {
  return value !== null && value !== undefined && Number.isFinite(Number(value))
}

export function formatNumber(value: number | null | undefined, digits = 1): string {
  if (!isFiniteNumber(value)) {
    return '—'
  }
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits
  })
}

export function formatInteger(value: number | null | undefined): string {
  return formatNumber(value, 0)
}

/**
 * 电价保留 4 位小数，与电价配置页一致。
 */
export function formatPrice(value: number | null | undefined): string {
  if (!isFiniteNumber(value)) {
    return '—'
  }
  return Number(value).toFixed(4)
}

/**
 * 蓄热百分比限制在 0-100，供进度条使用。
 */
export function clampPercent(value: number | null | undefined): number {
  if (!isFiniteNumber(value)) {
    return 0
  }
  return Math.min(100, Math.max(0, Number(value)))
}
