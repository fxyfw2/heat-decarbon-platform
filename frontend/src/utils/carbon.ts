/**
 * 能效碳排页的展示格式化：空值统一显示“—”，数值带千分位。
 */
export function formatCarbonValue(
  value: number | null | undefined,
  digits = 2
): string {
  if (value === null || value === undefined || Number.isNaN(value)) {
    return '—'
  }
  return value.toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits
  })
}

/**
 * 月份轴标签：由 `yyyy-MM` 转为 `M月`。
 */
export function formatCarbonMonth(month: string): string {
  return `${Number(month.slice(5, 7))}月`
}

/**
 * 统计区间文案：`2026-08` 至 `2026-11`；无数据时给出明确提示。
 */
export function formatCarbonRange(startMonth: string | null, endMonth: string | null): string {
  if (!startMonth || !endMonth) {
    return '暂无聚合数据'
  }
  return `${startMonth} 至 ${endMonth}`
}
