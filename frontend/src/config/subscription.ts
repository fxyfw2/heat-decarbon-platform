/**
 * 报表订阅页的固定选项与文案。
 * 编码与后端枚举一致，展示文案由后端下发或在类型层约束，不在此复制业务口径。
 */
export const TEMPLATE_OPTIONS = [
  { value: 'OVERVIEW', label: '运行总览' },
  { value: 'STEAM', label: '供汽报表' },
  { value: 'EFFICIENCY', label: '系统能效' },
  { value: 'ENERGY_SHARING', label: '分时能耗' },
  { value: 'CARBON', label: '能效碳排' },
  { value: 'HEALTH', label: '设备健康' }
] as const

export const PERIOD_OPTIONS = [
  { value: 'DAILY', label: '每日' },
  { value: 'WEEKLY', label: '每周一' },
  { value: 'MONTHLY', label: '每月 1 日' },
  { value: 'CRON', label: '自定义 Cron' }
] as const

export const FORMAT_OPTIONS = [
  { value: 'PDF', label: 'PDF' },
  { value: 'EXCEL', label: 'Excel' }
] as const

export const SEND_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'SUCCESS', label: '成功' },
  { value: 'FAIL', label: '失败' }
] as const

export const SUBSCRIPTION_NOTICE =
  '订阅基于邮件服务按周期自动生成并推送报表；发送失败会按策略自动重试，重试仍失败时在本页顶部提示并记录发送日志。'

export const DEFAULT_SEND_TIME = '08:00'

export const SUBSCRIPTION_SECTION_TITLES = {
  list: '订阅列表',
  logs: '发送日志'
} as const
