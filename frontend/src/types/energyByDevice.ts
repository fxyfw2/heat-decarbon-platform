import type { EnergyGranularity } from './timeSharingEnergy'

/**
 * 能耗数据宽表列，与后端 EnergyDeviceColumnVO 对应。
 */
export interface EnergyDeviceColumn {
  deviceId: number
  deviceName: string
}

/**
 * 能耗数据宽表行：values 顺序与 columns 一致，末位为系统总表。
 */
export interface EnergyByDeviceRow {
  time: string
  values: number[]
}

/**
 * 能耗数据宽表响应，与后端 EnergyByDeviceMatrixVO 对应。
 */
export interface EnergyByDeviceMatrix {
  columns: EnergyDeviceColumn[]
  pageNum: number
  pageSize: number
  total: number
  records: EnergyByDeviceRow[]
}

/**
 * 能耗数据查询条件；deviceId 为空表示展示全部电表列。
 */
export interface EnergyByDeviceFilter {
  deviceId?: number
  granularity: EnergyGranularity
  startDate: string
  endDate: string
}

/**
 * 分页查询条件。
 */
export interface EnergyByDeviceQuery extends EnergyByDeviceFilter {
  pageNum: number
  pageSize: number
}
