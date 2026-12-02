<template>
  <el-drawer
    v-model="visible"
    size="600px"
    :title="detail?.orderNo || '工单详情'"
    class="workorder-detail-drawer"
  >
    <div v-loading="loading" class="workorder-detail">
      <template v-if="detail">
        <header class="workorder-detail__head">
          <div class="workorder-detail__tags">
            <el-tag :type="statusTagType(detail.status)" effect="light">{{ detail.statusLabel }}</el-tag>
            <el-tag :type="priorityTagType(detail.priority)" effect="plain">
              {{ detail.priorityLabel }}优先级
            </el-tag>
            <el-tag type="info" effect="plain">{{ detail.sourceLabel }}</el-tag>
            <el-tag v-if="detail.overdue" type="danger" effect="dark">超时</el-tag>
          </div>
          <h2 class="workorder-detail__title">{{ detail.title }}</h2>
          <p class="workorder-detail__device">{{ detail.deviceName }}</p>
          <p class="workorder-detail__desc">{{ detail.description || '暂无描述' }}</p>
        </header>

        <div v-if="detail.overdue" class="workorder-detail__overdue">
          该工单已超过要求完成时间，请优先处理。
        </div>

        <dl class="workorder-detail__meta">
          <div class="meta-item">
            <dt>负责人</dt>
            <dd>{{ display(detail.assignee) }}</dd>
          </div>
          <div class="meta-item">
            <dt>创建人</dt>
            <dd>{{ display(detail.creatorName) }}</dd>
          </div>
          <div class="meta-item">
            <dt>创建时间</dt>
            <dd>{{ display(detail.createTime) }}</dd>
          </div>
          <div class="meta-item">
            <dt>要求完成时间</dt>
            <dd>{{ display(detail.deadline) }}</dd>
          </div>
          <div class="meta-item">
            <dt>接单时间</dt>
            <dd>{{ display(detail.acceptTime) }}</dd>
          </div>
          <div class="meta-item">
            <dt>处理完成时间</dt>
            <dd>{{ display(detail.finishTime) }}</dd>
          </div>
          <div class="meta-item">
            <dt>闭环时间</dt>
            <dd>{{ display(detail.closeTime) }}</dd>
          </div>
          <div class="meta-item">
            <dt>处理耗时</dt>
            <dd>{{ detail.costHours === null ? '--' : `${detail.costHours} h` }}</dd>
          </div>
        </dl>

        <div v-if="canManage" class="workorder-detail__actions">
          <template v-if="detail.status === 'PENDING'">
            <el-button type="primary" :loading="actionLoading" @click="handleAction('accept')">
              接单
            </el-button>
          </template>
          <template v-else-if="detail.status === 'PROCESSING'">
            <el-button
              v-if="canStartProcessing"
              type="primary"
              plain
              :loading="actionLoading"
              @click="handleAction('process')"
            >
              开始处理
            </el-button>
            <el-button type="primary" :loading="actionLoading" @click="handleAction('submit')">
              提交验收
            </el-button>
          </template>
          <template v-else-if="detail.status === 'PENDING_ACCEPTANCE'">
            <el-button type="success" :loading="actionLoading" @click="handleAction('close')">
              验收闭环
            </el-button>
            <el-button type="danger" plain :loading="actionLoading" @click="handleAction('reject')">
              退回
            </el-button>
          </template>
          <span v-else class="workorder-detail__closed">工单已闭环，无可执行流转动作。</span>
        </div>

        <el-tabs v-model="activeTab" class="workorder-detail__tabs">
          <el-tab-pane :label="`流转记录 (${detail.flows.length})`" name="FLOW">
            <el-timeline v-if="detail.flows.length" class="flow-timeline">
              <el-timeline-item
                v-for="flow in detail.flows"
                :key="flow.id"
                :type="flowType(flow.action)"
                :timestamp="flow.operateTime"
              >
                <div class="flow-item">
                  <div class="flow-item__head">
                    <span class="flow-item__action">{{ flow.actionLabel }}</span>
                    <span class="flow-item__transition">{{ flowTransition(flow) }}</span>
                  </div>
                  <div class="flow-item__operator">操作人：{{ display(flow.operatorName) }}</div>
                  <p v-if="flow.remark" class="flow-item__remark">{{ flow.remark }}</p>
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无流转记录" :image-size="60" />
          </el-tab-pane>

          <el-tab-pane :label="`附件 (${detail.attachments.length})`" name="ATTACHMENT">
            <div class="attachment-toolbar">
              <el-upload
                action="#"
                :accept="WORK_ORDER_ATTACHMENT_ACCEPT"
                :show-file-list="false"
                :before-upload="beforeUpload"
                :http-request="handleUpload"
                :disabled="!canManage || uploadLoading"
              >
                <el-button :icon="Upload" :loading="uploadLoading" :disabled="!canManage">
                  上传附件
                </el-button>
              </el-upload>
              <span class="attachment-toolbar__hint">{{ WORK_ORDER_ATTACHMENT_HINT }}</span>
            </div>

            <ul v-if="detail.attachments.length" class="attachment-list">
              <li v-for="file in detail.attachments" :key="file.id" class="attachment-item">
                <el-icon class="attachment-item__icon">
                  <Picture v-if="isImageAttachment(file)" />
                  <Document v-else />
                </el-icon>
                <div class="attachment-item__info">
                  <span class="attachment-item__name" :title="file.fileName">{{ file.fileName }}</span>
                  <span class="attachment-item__meta">
                    {{ formatSize(file.fileSize) }} · {{ file.uploadTime }}
                  </span>
                </div>
                <el-button link type="primary" @click="previewAttachment(file)">预览</el-button>
                <el-button v-if="canManage" link type="danger" @click="removeAttachment(file)">
                  删除
                </el-button>
              </li>
            </ul>
            <el-empty v-else description="暂无附件" :image-size="60" />
          </el-tab-pane>
        </el-tabs>
      </template>

      <el-empty v-else-if="!loading" description="工单不存在或已删除" :image-size="80" />
    </div>
  </el-drawer>

  <el-dialog
    v-model="previewVisible"
    :title="previewName"
    width="760px"
    append-to-body
    destroy-on-close
  >
    <img v-if="previewIsImage" :src="previewUrl" class="attachment-preview__image" alt="附件预览" />
    <iframe v-else :src="previewUrl" class="attachment-preview__frame" title="附件预览"></iframe>
  </el-dialog>
</template>

<script setup lang="ts">
/**
 * 工单详情抽屉：流转动作、流转时间线与附件上传/预览/删除。
 * 流转成功后以接口返回的详情覆盖本地状态，并通知父组件刷新看板与统计。
 */
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadRawFile, UploadRequestOptions } from 'element-plus'
import { Document, Picture, Upload } from '@element-plus/icons-vue'
import {
  acceptWorkOrder,
  closeWorkOrder,
  deleteWorkOrderAttachment,
  getWorkOrderAttachmentBlob,
  getWorkOrderDetail,
  rejectWorkOrder,
  startWorkOrderProcessing,
  submitWorkOrder,
  uploadWorkOrderAttachment
} from '@/api/workorder'
import type {
  WorkOrderAttachmentRecord,
  WorkOrderDetail,
  WorkOrderFlowActionCode,
  WorkOrderFlowPayload,
  WorkOrderFlowRecord,
  WorkOrderPriorityCode,
  WorkOrderStatusCode
} from '@/types/workorder'
import {
  WORK_ORDER_ATTACHMENT_ACCEPT,
  WORK_ORDER_ATTACHMENT_EXTENSIONS,
  WORK_ORDER_ATTACHMENT_HINT,
  WORK_ORDER_ATTACHMENT_MAX_BYTES,
  WORK_ORDER_ATTACHMENT_SIZE_MESSAGE,
  WORK_ORDER_ATTACHMENT_TYPE_MESSAGE
} from '@/config/workorder'

type ActionKey = 'accept' | 'process' | 'submit' | 'close' | 'reject'

const ACTION_LABELS: Record<ActionKey, string> = {
  accept: '接单',
  process: '开始处理',
  submit: '提交验收',
  close: '验收闭环',
  reject: '验收退回'
}

const props = defineProps<{
  modelValue: boolean
  orderId: number | null
  canManage: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  changed: []
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const detail = ref<WorkOrderDetail | null>(null)
const loading = ref(false)
const actionLoading = ref(false)
const uploadLoading = ref(false)
const activeTab = ref('FLOW')
const previewVisible = ref(false)
const previewUrl = ref('')
const previewName = ref('')
const previewIsImage = ref(true)

const canStartProcessing = computed(() => {
  if (!detail.value || detail.value.status !== 'PROCESSING') {
    return false
  }
  const latest = detail.value.flows.length
    ? detail.value.flows[detail.value.flows.length - 1]
    : null
  return !latest || latest.action !== 'PROCESS'
})

watch(
  [() => props.modelValue, () => props.orderId],
  ([open]) => {
    if (open) {
      activeTab.value = 'FLOW'
      void loadDetail()
    }
  },
  { immediate: true }
)

watch(previewVisible, (open) => {
  if (!open) {
    revokePreview()
  }
})

onBeforeUnmount(revokePreview)

async function loadDetail(): Promise<void> {
  if (!props.orderId) {
    detail.value = null
    return
  }
  loading.value = true
  try {
    detail.value = await getWorkOrderDetail(props.orderId)
  } catch {
    detail.value = null
  } finally {
    loading.value = false
  }
}

async function handleAction(action: ActionKey): Promise<void> {
  if (!detail.value || actionLoading.value) {
    return
  }
  let remark: string | undefined
  try {
    if (action === 'reject') {
      const { value } = await ElMessageBox.prompt('请填写退回原因，便于负责人重新处理', ACTION_LABELS[action], {
        confirmButtonText: '确认退回',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '例如：复测振动仍超限，请重新紧固后再次提交',
        inputValidator: (value: string) => (String(value ?? '').trim() ? true : '请填写退回原因')
      })
      remark = value.trim()
    } else if (action === 'submit' || action === 'close') {
      const { value } = await ElMessageBox.prompt(
        action === 'submit' ? '处理说明（选填）' : '验收意见（选填）',
        ACTION_LABELS[action],
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputType: 'textarea',
          inputPlaceholder: action === 'submit' ? '例如：已更换轴承并复测振动' : '例如：验收通过'
        }
      )
      remark = value?.trim() || undefined
    } else {
      await ElMessageBox.confirm(
        action === 'accept' ? '确认接单并进入处理中？' : '确认开始处理并记录开工时间？',
        ACTION_LABELS[action],
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
      )
    }
  } catch {
    return
  }

  actionLoading.value = true
  try {
    const updated = await callAction(action, remark)
    detail.value = updated
    ElMessage.success(`${ACTION_LABELS[action]}成功`)
    emit('changed')
  } catch {
    // 状态冲突等业务错误由全局拦截器提示，保留当前详情供刷新
  } finally {
    actionLoading.value = false
  }
}

function callAction(action: ActionKey, remark?: string): Promise<WorkOrderDetail> {
  const id = detail.value!.id
  const payload: WorkOrderFlowPayload = remark ? { remark } : {}
  switch (action) {
    case 'accept':
      return acceptWorkOrder(id, payload)
    case 'process':
      return startWorkOrderProcessing(id, payload)
    case 'submit':
      return submitWorkOrder(id, payload)
    case 'close':
      return closeWorkOrder(id, payload)
    case 'reject':
      return rejectWorkOrder(id, payload)
    default:
      throw new Error(`未知流转动作：${action}`)
  }
}

function beforeUpload(file: UploadRawFile): boolean {
  const name = file.name.toLowerCase()
  const extension = name.includes('.') ? name.slice(name.lastIndexOf('.') + 1) : ''
  if (!WORK_ORDER_ATTACHMENT_EXTENSIONS.includes(extension)) {
    ElMessage.warning(WORK_ORDER_ATTACHMENT_TYPE_MESSAGE)
    return false
  }
  if (file.size > WORK_ORDER_ATTACHMENT_MAX_BYTES) {
    ElMessage.warning(WORK_ORDER_ATTACHMENT_SIZE_MESSAGE)
    return false
  }
  return true
}

async function handleUpload(options: UploadRequestOptions): Promise<void> {
  if (!detail.value || uploadLoading.value) {
    return
  }
  uploadLoading.value = true
  try {
    await uploadWorkOrderAttachment(detail.value.id, options.file)
    ElMessage.success('附件已上传')
    await loadDetail()
    emit('changed')
  } catch {
    // 类型、大小或存储失败由服务端与全局拦截器提示
  } finally {
    uploadLoading.value = false
  }
}

async function previewAttachment(file: WorkOrderAttachmentRecord): Promise<void> {
  if (!detail.value) {
    return
  }
  try {
    const blob = await getWorkOrderAttachmentBlob(detail.value.id, file.id)
    revokePreview()
    previewUrl.value = URL.createObjectURL(blob)
    previewIsImage.value = (file.fileType || '').startsWith('image/')
      || /\.(jpe?g|png|webp|gif)$/i.test(file.fileName)
    previewName.value = file.fileName
    previewVisible.value = true
  } catch {
    // 文件缺失或读取失败由全局拦截器提示
  }
}

async function removeAttachment(file: WorkOrderAttachmentRecord): Promise<void> {
  if (!detail.value) {
    return
  }
  try {
    await ElMessageBox.confirm(`确认删除附件“${file.fileName}”？`, '删除附件', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteWorkOrderAttachment(detail.value.id, file.id)
    ElMessage.success('附件已删除')
    await loadDetail()
    emit('changed')
  } catch {
    // 删除失败由全局拦截器提示
  }
}

function revokePreview(): void {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = ''
  }
}

function statusTagType(status: WorkOrderStatusCode): 'primary' | 'success' | 'warning' | 'info' | 'danger' {
  switch (status) {
    case 'PENDING':
      return 'info'
    case 'PROCESSING':
      return 'warning'
    case 'PENDING_ACCEPTANCE':
      return 'primary'
    case 'CLOSED':
      return 'success'
    default:
      return 'info'
  }
}

function priorityTagType(priority: WorkOrderPriorityCode): 'primary' | 'success' | 'warning' | 'info' | 'danger' {
  switch (priority) {
    case 'HIGH':
      return 'danger'
    case 'LOW':
      return 'info'
    default:
      return 'warning'
  }
}

function flowType(action: WorkOrderFlowActionCode): 'primary' | 'success' | 'warning' | 'info' | 'danger' {
  switch (action) {
    case 'CREATE':
      return 'info'
    case 'SUBMIT':
      return 'warning'
    case 'CLOSE':
      return 'success'
    case 'REJECT':
      return 'danger'
    default:
      return 'primary'
  }
}

function flowTransition(flow: WorkOrderFlowRecord): string {
  if (!flow.fromStatus) {
    return `→ ${flow.toStatusLabel}`
  }
  if (flow.fromStatus === flow.toStatus) {
    return flow.toStatusLabel
  }
  return `${flow.fromStatusLabel} → ${flow.toStatusLabel}`
}

function isImageAttachment(file: WorkOrderAttachmentRecord): boolean {
  return (file.fileType || '').startsWith('image/')
    || /\.(jpe?g|png|webp|gif)$/i.test(file.fileName)
}

function formatSize(bytes: number): string {
  if (bytes >= 1024 * 1024) {
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
  }
  if (bytes >= 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`
  }
  return `${bytes} B`
}

function display(value: string | number | null | undefined): string {
  return value === null || value === undefined || value === '' ? '--' : String(value)
}
</script>

<style scoped>
.workorder-detail {
  min-height: 320px;
}

.workorder-detail__head {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.workorder-detail__tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.workorder-detail__title {
  margin: 0;
  font-size: 19px;
  font-weight: 650;
  line-height: 1.4;
  color: var(--td-color-text);
}

.workorder-detail__device {
  margin: 0;
  font-size: 13px;
  font-weight: 600;
  color: var(--td-color-primary);
}

.workorder-detail__desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--td-color-text-secondary);
  white-space: pre-wrap;
}

.workorder-detail__overdue {
  margin-top: 14px;
  padding: 10px 14px;
  border: 1px solid #ffd3d6;
  border-radius: var(--td-radius-sm);
  background: #fff5f5;
  font-size: 13px;
  font-weight: 600;
  color: var(--td-color-danger);
}

.workorder-detail__meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1px;
  margin: 16px 0 0;
  overflow: hidden;
  border: 1px solid var(--td-color-border-light);
  border-radius: var(--td-radius-md);
  background: var(--td-color-border-light);
}

.meta-item {
  display: flex;
  align-items: baseline;
  gap: 8px;
  padding: 10px 14px;
  background: #fbfcfe;
}

.meta-item dt {
  flex: none;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.meta-item dd {
  margin: 0;
  overflow: hidden;
  font-size: 13px;
  color: var(--td-color-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.workorder-detail__actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-top: 18px;
  padding: 14px;
  border: 1px dashed var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: #f8fafc;
}

.workorder-detail__closed {
  font-size: 13px;
  color: var(--td-color-text-tertiary);
}

.workorder-detail__tabs {
  margin-top: 12px;
}

.flow-timeline {
  padding: 8px 4px 0;
}

.flow-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding-bottom: 6px;
}

.flow-item__head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.flow-item__action {
  font-size: 13px;
  font-weight: 650;
  color: var(--td-color-text);
}

.flow-item__transition {
  padding: 1px 8px;
  border-radius: 999px;
  background: var(--td-color-primary-light);
  font-size: 12px;
  color: var(--td-color-primary-dark);
}

.flow-item__operator {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.flow-item__remark {
  margin: 4px 0 0;
  padding: 8px 10px;
  border-left: 2px solid var(--td-color-border);
  background: #f8fafc;
  font-size: 12px;
  line-height: 1.6;
  color: var(--td-color-text-secondary);
  white-space: pre-wrap;
}

.attachment-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  padding: 4px 2px 14px;
}

.attachment-toolbar__hint {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 1px solid var(--td-color-border-light);
  border-radius: var(--td-radius-sm);
  background: #fbfcfe;
}

.attachment-item__icon {
  flex: none;
  font-size: 22px;
  color: var(--td-color-primary);
}

.attachment-item__info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.attachment-item__name {
  overflow: hidden;
  font-size: 13px;
  font-weight: 550;
  color: var(--td-color-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.attachment-item__meta {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.attachment-preview__image {
  display: block;
  max-width: 100%;
  max-height: 70vh;
  margin: 0 auto;
  object-fit: contain;
}

.attachment-preview__frame {
  width: 100%;
  height: 70vh;
  border: 0;
  background: #fff;
}
</style>
