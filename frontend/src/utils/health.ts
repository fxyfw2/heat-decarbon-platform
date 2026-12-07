import type { HealthBandCode } from '@/types/health'

/**
 * 健康分格式化：保留 1 位小数，空值显示“—”。
 */
export function formatHealthScore(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return Number(value).toFixed(1)
}

/**
 * 效率展示：热泵按 COP 两位小数，锅炉/泵/余热按 0-1 比值换算为百分比。
 */
export function formatEfficiency(
  current: number | null | undefined,
  rated: number | null | undefined,
  unit: string
): string {
  if (current === null || current === undefined || rated === null || rated === undefined) {
    return '—'
  }
  if (unit === '%') {
    return `${(Number(current) * 100).toFixed(2)} / ${(Number(rated) * 100).toFixed(2)}`
  }
  return `${Number(current).toFixed(2)} / ${Number(rated).toFixed(2)}`
}

/**
 * 运行时长展示：千分位、不保留小数。
 */
export function formatRunningHours(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return Number(value).toLocaleString('zh-CN', { maximumFractionDigits: 0 })
}

/**
 * 剩余寿命展示：保留 1 位小数。
 */
export function formatLifeYears(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return Number(value).toFixed(1)
}

/**
 * 分项得分配色：沿用绿/黄/红三级。
 */
export function componentScoreColor(score: number | null | undefined): string {
  if (score === null || score === undefined) {
    return '#98a2b3'
  }
  if (Number(score) >= 85) {
    return '#1fbf75'
  }
  if (Number(score) >= 70) {
    return '#f79009'
  }
  return '#f04438'
}

/**
 * 健康分等级标签类型，供 el-tag 使用。
 */
export function bandTagType(band: HealthBandCode): 'success' | 'warning' | 'danger' {
  if (band === 'GREEN') {
    return 'success'
  }
  return band === 'YELLOW' ? 'warning' : 'danger'
}
