/**
 * 电锅炉运行时段，与后端 BoilerPeriodVO 对应。
 * 结束时段小于开始时段表示跨零点，如 22:00-13:50。
 */
export interface BoilerPeriod {
  id: number
  startTime: string
  endTime: string
  running: boolean
  sortNo: number
}

/**
 * 整份保存时的单条时段，与后端 BoilerPeriodItem 对应。
 */
export interface BoilerPeriodPayloadItem {
  startTime: string
  endTime: string
  running: boolean
}

/**
 * 页面编辑行：key 仅用于列表渲染与冲突高亮，不提交后端。
 */
export interface BoilerPeriodRow {
  key: number
  startTime: string
  endTime: string
  running: boolean
}
