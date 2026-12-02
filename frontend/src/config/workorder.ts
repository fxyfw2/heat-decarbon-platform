/**
 * 工单附件前端校验默认值，与 application.yml 的 thermal.attachment 默认值保持一致。
 * 服务端始终以配置为准；修改白名单或上限时需同步此文件，避免前端提示与后端拒绝口径漂移。
 */
export const WORK_ORDER_ATTACHMENT_EXTENSIONS = ['jpg', 'jpeg', 'png', 'webp', 'gif', 'pdf']

export const WORK_ORDER_ATTACHMENT_ACCEPT = WORK_ORDER_ATTACHMENT_EXTENSIONS
  .map((extension) => `.${extension}`)
  .join(',')

export const WORK_ORDER_ATTACHMENT_MAX_BYTES = 10 * 1024 * 1024

const EXTENSION_LABEL = WORK_ORDER_ATTACHMENT_EXTENSIONS
  .map((extension) => extension.toUpperCase())
  .join('/')

const MAX_SIZE_LABEL = `${Math.round(WORK_ORDER_ATTACHMENT_MAX_BYTES / (1024 * 1024))} MB`

export const WORK_ORDER_ATTACHMENT_HINT = `支持 ${EXTENSION_LABEL}，单个不超过 ${MAX_SIZE_LABEL}`

export const WORK_ORDER_ATTACHMENT_TYPE_MESSAGE = `仅支持 ${EXTENSION_LABEL} 格式的附件`

export const WORK_ORDER_ATTACHMENT_SIZE_MESSAGE = `附件大小不能超过 ${MAX_SIZE_LABEL}`
