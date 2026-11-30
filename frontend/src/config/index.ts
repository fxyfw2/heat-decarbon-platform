export const APP_NAME = import.meta.env.VITE_APP_TITLE || '工业热力脱碳数智化控制软件'
export const APP_VERSION = 'V1.0'
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1'
export const TOKEN_KEY = 'thermal_decarbon_token'

/**
 * 实时通道地址：开发环境经 Vite 代理转发 /ws，生产环境与页面同源。
 * 需要独立网关地址时通过 VITE_WS_URL 覆盖。
 */
export const WS_URL = import.meta.env.VITE_WS_URL || `${location.protocol === 'https:' ? 'wss:' : 'ws:'}//${location.host}/ws/realtime`
