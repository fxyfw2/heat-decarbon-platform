import type { ScenePoint } from '@/types/scene'

/**
 * 测点类型对应的展示小数位；未列出的类型保留 1 位。
 */
const POINT_DIGITS: Record<string, number> = {
  PRESSURE: 2,
  ENERGY: 0
}

/**
 * 测点值格式化：空值输出破折号，单位原样拼接。
 */
export function formatScenePoint(point: ScenePoint): string {
  if (point.value === null || point.value === undefined) {
    return '—'
  }
  const numeric = Number(point.value)
  if (!Number.isFinite(numeric)) {
    return '—'
  }
  const digits = POINT_DIGITS[point.type] ?? 1
  const text = numeric.toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits
  })
  return point.unit ? `${text} ${point.unit}` : text
}
