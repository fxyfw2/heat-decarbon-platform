import type { AdjustModeCode, RunModeCode } from '@/types/realtime'

/**
 * 运行模式与调节模式的本地文案。
 *
 * <p>切换按钮使用短标签；状态徽标与确认框使用完整标签。服务端推送的
 * {@code runModeLabel} / {@code adjustModeLabel} 优先用于展示当前模式，
 * 本文件只作为选项文案与缺省回退，避免同一套文案散落在多个组件里。</p>
 */
export const RUN_MODE_OPTIONS: ReadonlyArray<{ value: RunModeCode; label: string }> = [
  { value: 'AI', label: 'AI' },
  { value: 'MANUAL', label: '手动' },
  { value: 'AUTO', label: '自动' }
]

export const ADJUST_MODE_OPTIONS: ReadonlyArray<{ value: AdjustModeCode; label: string }> = [
  { value: 'CARBON', label: '碳模式' },
  { value: 'ECONOMY', label: '经济模式' }
]

export const RUN_MODE_LABELS: Record<RunModeCode, string> = {
  AI: 'AI 模式',
  AUTO: '自动模式',
  MANUAL: '手动模式'
}

export const ADJUST_MODE_LABELS: Record<AdjustModeCode, string> = {
  ECONOMY: '经济模式',
  CARBON: '碳模式'
}
