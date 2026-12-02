import axios, { type AxiosError, type AxiosRequestConfig, type InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { API_BASE_URL } from '@/config'
import { getToken, removeToken } from '@/utils/auth'
import { BusinessError, type ApiResult } from '@/types/api'

const service = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000
})

service.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 二进制请求（responseType: 'blob'）失败时，后端仍返回 JSON 错误外壳，需先按文本解析。
 */
async function parseBlobResult(blob: Blob): Promise<ApiResult<unknown> | undefined> {
  if (!blob.type.includes('json')) {
    return undefined
  }
  try {
    return JSON.parse(await blob.text()) as ApiResult<unknown>
  } catch {
    return undefined
  }
}

service.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiResult<unknown> | Blob>) => {
    const status = error.response?.status
    const raw = error.response?.data
    const result = raw instanceof Blob ? await parseBlobResult(raw) : raw
    const message = result?.message || (status ? `请求失败（HTTP ${status}）` : '网络连接异常，请检查后端服务是否已启动')
    const isLoginRequest = Boolean(error.config?.url?.includes('/auth/login'))
    const silent = error.config?.silent === true

    if (status === 401 && !isLoginRequest) {
      removeToken()
      if (!silent) {
        ElMessage.warning(message)
      }
      redirectToLogin()
    } else if (!silent) {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  }
)

/**
 * 统一请求入口：剥掉 code/message 外壳，只返回业务数据。
 */
async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await service.request<ApiResult<T>>(config)
  const result = response.data
  if (result.code === 0) {
    return result.data
  }
  if (!config.silent) {
    ElMessage.error(result.message || '请求失败')
  }
  throw new BusinessError(result.code, result.message)
}

function redirectToLogin(): void {
  if (window.location.pathname === '/login') {
    return
  }
  const current = `${window.location.pathname}${window.location.search}`
  window.location.replace(`/login?redirect=${encodeURIComponent(current)}`)
}

export const http = {
  get<T>(url: string, params?: Record<string, unknown>, config?: AxiosRequestConfig): Promise<T> {
    return request<T>({ ...config, url, method: 'get', params })
  },
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return request<T>({ ...config, url, method: 'post', data })
  },
  put<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return request<T>({ ...config, url, method: 'put', data })
  },
  delete<T>(url: string, params?: Record<string, unknown>, config?: AxiosRequestConfig): Promise<T> {
    return request<T>({ ...config, url, method: 'delete', params })
  },
  /**
   * 下载二进制内容（附件预览、文件导出）；错误响应仍由全局拦截器提示。
   */
  async getBlob(url: string, config?: AxiosRequestConfig): Promise<Blob> {
    const response = await service.get<Blob>(url, { ...config, responseType: 'blob' })
    return response.data
  }
}

export default service
