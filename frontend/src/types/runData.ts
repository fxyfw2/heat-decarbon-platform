import type { TimeGranularity } from './analysis'

/**
 * 运行数据列表行，与后端 RunDataVO 对应。
 */
export interface RunData {
  time: string
  heatSupplyGj: number
  gAreaFlowKg: number
  hAreaFlowKg: number
  boilerFlowKg: number
  terminalFlowKg: number
}

/**
 * 运行数据查询条件：系统级汇总口径，无设备维度。
 */
export interface RunDataFilter {
  granularity: TimeGranularity
  startDate: string
  endDate: string
}

/**
 * 分页查询条件。
 */
export interface RunDataQuery extends RunDataFilter {
  pageNum: number
  pageSize: number
}
