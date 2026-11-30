/**
 * 后端统一响应体，与 Result<T> 对应。
 */
export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

/**
 * 后端统一分页体，与 PageResult<T> 对应。
 */
export interface PageResult<T> {
  pageNum: number
  pageSize: number
  total: number
  records: T[]
}

/**
 * 业务状态码异常：HTTP 层成功但业务码非 0 时抛出。
 */
export class BusinessError extends Error {
  readonly code: number

  constructor(code: number, message: string) {
    super(message)
    this.name = 'BusinessError'
    this.code = code
  }
}

declare module 'axios' {
  export interface AxiosRequestConfig<D = any> {
    /**
     * 静默请求：失败时不弹全局错误提示，由调用方自行降级。
     */
    silent?: boolean
  }
}

export {}
