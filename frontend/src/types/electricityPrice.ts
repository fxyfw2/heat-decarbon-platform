/**
 * 分时电价档案，与后端 ElectricityPriceVO 对应。
 * 同一月份可存在多个版本，以生效日期区分。
 */
export interface ElectricityPrice {
  id: number
  priceMonth: string
  effectiveDate: string
  sharpPrice: number
  peakPrice: number
  flatPrice: number
  valleyPrice: number
  deepValleyPrice: number
  updateTime: string
}

/**
 * 新增/编辑入参，与后端 ElectricityPriceSaveRequest 对应。
 */
export interface ElectricityPricePayload {
  priceMonth: string
  effectiveDate: string
  sharpPrice: number
  peakPrice: number
  flatPrice: number
  valleyPrice: number
  deepValleyPrice: number
}

/**
 * 表单模型：五段电价在填写前为 undefined，提交前统一校验。
 */
export interface ElectricityPriceForm {
  priceMonth: string
  effectiveDate: string
  sharpPrice: number | undefined
  peakPrice: number | undefined
  flatPrice: number | undefined
  valleyPrice: number | undefined
  deepValleyPrice: number | undefined
}
