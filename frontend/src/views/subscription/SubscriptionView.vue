<template>
  <section class="subscription-page">
    <header class="subscription-page__head">
      <div class="subscription-page__heading">
        <h1 class="subscription-page__title">报表订阅</h1>
        <p class="subscription-page__subtitle">
          配置运行、供汽、能效、碳排与设备健康报表的定时邮件推送，并追溯每次投递结果。
        </p>
      </div>
      <el-button v-if="canManage" type="primary" :icon="Plus" @click="openCreate">新建订阅</el-button>
    </header>

    <el-alert
      class="subscription-page__notice"
      type="info"
      :closable="false"
      show-icon
      :title="SUBSCRIPTION_NOTICE"
    />

    <div v-if="reminders.length > 0" class="subscription-reminder">
      <div class="subscription-reminder__text">
        <strong>发送失败提醒</strong>
        <span>{{ reminderText }}</span>
      </div>
      <el-button link type="danger" @click="showFailedLogs">查看失败日志</el-button>
    </div>

    <section class="subscription-panel">
      <header class="subscription-panel__head">
        <h2>{{ SUBSCRIPTION_SECTION_TITLES.list }}</h2>
        <span>共 {{ subscriptions.length }} 个订阅</span>
      </header>

      <div v-if="listFailed && !listLoading" class="subscription-panel__error">
        订阅加载失败，请检查后端服务或稍后重试。
        <el-button link type="primary" @click="loadSubscriptions">重试</el-button>
      </div>

      <el-table
        v-loading="listLoading"
        :data="subscriptions"
        empty-text="暂无订阅，请点击右上角“新建订阅”"
        class="subscription-table"
      >
        <el-table-column prop="subscriptionName" label="名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="模板" width="120" align="center">
          <template #default="{ row }">
            <el-tag effect="plain">{{ row.templateLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="接收人" min-width="220">
          <template #default="{ row }">
            <el-tooltip v-if="row.receiverCount > 0" :content="row.receivers.join('、')" placement="top">
              <span class="subscription-table__receivers">{{ receiversText(row) }}</span>
            </el-tooltip>
            <span v-else class="subscription-table__muted">未配置</span>
          </template>
        </el-table-column>
        <el-table-column prop="periodLabel" label="周期" width="170" />
        <el-table-column prop="formatLabel" label="格式" width="90" align="center" />
        <el-table-column label="启用" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.enabled"
              :loading="togglingId === row.id"
              :disabled="!canManage"
              @change="handleToggle(row, $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="最近发送" width="190">
          <template #default="{ row }">
            <div v-if="row.lastSendTime" class="subscription-table__last-send">
              <el-tag :type="row.lastSendStatus === 'SUCCESS' ? 'success' : 'danger'" effect="plain" size="small">
                {{ row.lastSendStatusLabel }}
              </el-tag>
              <span>{{ row.lastSendTime }}</span>
            </div>
            <span v-else class="subscription-table__muted">暂无发送</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :loading="sendingId === row.id"
              :disabled="!canManage"
              @click="handleSend(row)"
            >
              立即发送
            </el-button>
            <el-button link type="primary" :disabled="!canManage" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :disabled="!canManage" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="subscription-panel">
      <header class="subscription-panel__head">
        <h2>{{ SUBSCRIPTION_SECTION_TITLES.logs }}</h2>
        <el-select
          v-model="logQuery.status"
          class="subscription-panel__filter"
          @change="handleStatusChange"
        >
          <el-option
            v-for="option in SEND_STATUS_OPTIONS"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </header>

      <el-table
        v-loading="logLoading"
        :data="logs"
        empty-text="暂无发送日志"
        class="subscription-table"
      >
        <el-table-column prop="sendTime" label="发送时间" width="175" />
        <el-table-column prop="subscriptionName" label="订阅名称" min-width="150" show-overflow-tooltip />
        <el-table-column label="渠道" width="90" align="center">
          <template #default>邮件</template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="详情" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">{{ row.detail || '--' }}</template>
        </el-table-column>
        <el-table-column label="重试次数" width="100" align="center">
          <template #default="{ row }">{{ row.retryCount }} 次</template>
        </el-table-column>
        <el-table-column label="失败原因" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ row.failReason || '--' }}</template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:page-num="logQuery.pageNum"
        v-model:page-size="logQuery.pageSize"
        :total="logTotal"
        @change="loadLogs"
      />
    </section>

    <SubscriptionFormDialog
      v-model="dialogVisible"
      :subscription="editing"
      :saving="saving"
      @submit="handleDialogSubmit"
    />
  </section>
</template>

<script setup lang="ts">
/**
 * 报表订阅页：说明提示条、失败提醒、订阅列表与发送日志。
 * 列表直达接口返回全部订阅；启停、立即发送、编辑与删除均需 subscription:manage，
 * 只读账号隐藏新建按钮并禁用开关与操作按钮。
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import TablePagination from '@/components/table/TablePagination.vue'
import SubscriptionFormDialog from './components/SubscriptionFormDialog.vue'
import {
  deleteSubscription,
  getSendLogs,
  getSendReminders,
  listSubscriptions,
  sendSubscriptionNow,
  toggleSubscription,
  createSubscription,
  updateSubscription
} from '@/api/subscription'
import {
  SEND_STATUS_OPTIONS,
  SUBSCRIPTION_NOTICE,
  SUBSCRIPTION_SECTION_TITLES
} from '@/config/subscription'
import { usePagedQuery } from '@/composables/usePagedQuery'
import { useUserStore } from '@/stores/user'
import type {
  SendLogQuery,
  SendLogRecord,
  SendStatus,
  SubscriptionPayload,
  SubscriptionRecord
} from '@/types/subscription'

const userStore = useUserStore()
const canManage = computed(() => userStore.hasPermission('subscription:manage'))

const subscriptions = ref<SubscriptionRecord[]>([])
const listLoading = ref(false)
const listFailed = ref(false)
const reminders = ref<SendLogRecord[]>([])

const togglingId = ref<number | null>(null)
const sendingId = ref<number | null>(null)

const dialogVisible = ref(false)
const editing = ref<SubscriptionRecord | null>(null)
const saving = ref(false)

const logQuery = reactive<SendLogQuery>({ pageNum: 1, pageSize: 10, status: '' })
const {
  records: logs,
  total: logTotal,
  loading: logLoading,
  load: loadLogs,
  search: searchLogs
} = usePagedQuery(logQuery, (query) => getSendLogs(query))

const reminderText = computed(() => {
  const first = reminders.value[0]
  if (!first) {
    return ''
  }
  const prefix = reminders.value.length > 1
    ? `“${first.subscriptionName}”等 ${reminders.value.length} 个订阅`
    : `“${first.subscriptionName}”`
  return `${prefix}最近一次发送失败：${first.failReason || '未记录失败原因'}`
})

onMounted(() => {
  void loadSubscriptions()
  void loadReminders()
  void loadLogs()
})

async function loadSubscriptions(): Promise<void> {
  listLoading.value = true
  listFailed.value = false
  try {
    subscriptions.value = await listSubscriptions()
  } catch {
    listFailed.value = true
  } finally {
    listLoading.value = false
  }
}

async function loadReminders(): Promise<void> {
  try {
    reminders.value = await getSendReminders()
  } catch {
    reminders.value = []
  }
}

function receiversText(row: SubscriptionRecord): string {
  const first = row.receivers[0] ?? ''
  return row.receiverCount > 1 ? `${first} 等 ${row.receiverCount} 人` : first
}

function statusTagType(status: SendStatus): 'success' | 'danger' {
  return status === 'SUCCESS' ? 'success' : 'danger'
}

function openCreate(): void {
  editing.value = null
  dialogVisible.value = true
}

function openEdit(row: SubscriptionRecord): void {
  editing.value = row
  dialogVisible.value = true
}

async function handleDialogSubmit(payload: SubscriptionPayload): Promise<void> {
  saving.value = true
  try {
    if (editing.value) {
      await updateSubscription(editing.value.id, payload)
      ElMessage.success('订阅已保存')
    } else {
      await createSubscription(payload)
      ElMessage.success('订阅已创建')
    }
    dialogVisible.value = false
    await loadSubscriptions()
  } catch {
    // 请求拦截器已提示失败原因，保留弹窗内容
  } finally {
    saving.value = false
  }
}

async function handleToggle(row: SubscriptionRecord, value: string | number | boolean): Promise<void> {
  const enabled = Boolean(value)
  togglingId.value = row.id
  try {
    const updated = await toggleSubscription(row.id, enabled)
    row.enabled = updated.enabled
    ElMessage.success(enabled ? '订阅已启用' : '订阅已停用')
  } catch {
    // 请求拦截器已提示失败原因，开关保持原状态
  } finally {
    togglingId.value = null
  }
}

async function handleSend(row: SubscriptionRecord): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `将立即为“${row.subscriptionName}”生成报表并推送给 ${row.receiverCount} 位接收人，是否继续？`,
      '立即发送',
      { type: 'warning', confirmButtonText: '发送', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  sendingId.value = row.id
  try {
    const result = await sendSubscriptionNow(row.id)
    if (result.success) {
      const retryText = result.retryCount > 0 ? `（重试 ${result.retryCount} 次后成功）` : ''
      ElMessage.success(`已推送至 ${result.receiverCount} 位接收人${retryText}`)
    } else {
      ElMessage.error(result.failReason || '发送失败，请检查 SMTP 与收件人配置')
    }
    await Promise.all([loadSubscriptions(), loadReminders(), loadLogs()])
  } catch {
    // 请求拦截器已提示失败原因
  } finally {
    sendingId.value = null
  }
}

async function handleDelete(row: SubscriptionRecord): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `删除“${row.subscriptionName}”后将不再定时推送，历史发送日志保留。`,
      '删除订阅',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await deleteSubscription(row.id)
    ElMessage.success('订阅已删除')
    await loadSubscriptions()
  } catch {
    // 请求拦截器已提示失败原因
  }
}

function handleStatusChange(): void {
  void searchLogs()
}

function showFailedLogs(): void {
  logQuery.status = 'FAIL'
  void searchLogs()
}
</script>

<style scoped>
.subscription-page {
  min-height: calc(100vh - 108px);
  padding: 20px 24px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.subscription-page__head {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.subscription-page__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.subscription-page__subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.subscription-page__notice {
  margin-top: 12px;
}

.subscription-reminder {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 8px 16px;
  margin-top: 12px;
  padding: 10px 14px;
  border: 1px solid rgba(240, 68, 56, 0.25);
  border-radius: var(--td-radius-sm);
  background: #fef3f2;
}

.subscription-reminder__text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--td-color-danger);
}

.subscription-reminder__text strong {
  font-size: 13px;
}

.subscription-panel {
  margin-top: 16px;
  padding: 16px 18px 14px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
}

.subscription-panel__head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 8px 12px;
  margin-bottom: 10px;
}

.subscription-panel__head h2 {
  font-size: 15px;
  font-weight: 600;
  color: var(--td-color-text);
}

.subscription-panel__head span {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.subscription-panel__filter {
  width: 140px;
}

.subscription-panel__error {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  padding: 8px 12px;
  border: 1px solid rgba(240, 68, 56, 0.25);
  border-radius: var(--td-radius-sm);
  background: #fef3f2;
  font-size: 12px;
  color: var(--td-color-danger);
}

.subscription-table__receivers {
  color: var(--td-color-text);
}

.subscription-table__last-send {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.subscription-table__muted {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}
</style>
