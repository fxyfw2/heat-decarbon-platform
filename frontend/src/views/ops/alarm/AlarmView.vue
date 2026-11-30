<template>
  <section class="alarm-page">
    <header class="alarm-page__head">
      <h1 class="alarm-page__title">告警记录</h1>
    </header>

    <AlarmStatsCards :stats="stats" />

    <el-tabs v-model="activeTab" class="alarm-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="实时告警" name="REALTIME" />
      <el-tab-pane label="抑制列表" name="SUPPRESS" />
      <el-tab-pane label="历史列表" name="HISTORY" />
    </el-tabs>

    <div v-if="activeTab !== 'SUPPRESS'" class="alarm-filter">
      <el-input
        v-model="filter.deviceName"
        placeholder="设备名称"
        clearable
        class="alarm-filter__device"
        @keyup.enter="handleAlarmSearch"
      />
      <el-select v-model="filter.alarmType" placeholder="告警类型" clearable class="alarm-filter__select">
        <el-option
          v-for="option in ALARM_TYPE_OPTIONS"
          :key="option.value"
          :label="option.label"
          :value="option.value"
        />
      </el-select>
      <el-select v-model="filter.alarmLevel" placeholder="告警级别" clearable class="alarm-filter__select">
        <el-option
          v-for="option in ALARM_LEVEL_OPTIONS"
          :key="option.value"
          :label="option.label"
          :value="option.value"
        />
      </el-select>
      <el-date-picker
        :model-value="dateRange"
        type="daterange"
        value-format="YYYY-MM-DD"
        range-separator="-"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        class="alarm-filter__date"
        @change="handleDateChange"
      />
      <el-button type="primary" :icon="Search" @click="handleAlarmSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleAlarmReset">重置</el-button>
    </div>

    <div v-else class="alarm-filter">
      <el-input
        v-model="suppressDeviceName"
        placeholder="设备名称"
        clearable
        class="alarm-filter__device"
        @keyup.enter="handleSuppressSearch"
      />
      <el-button type="primary" :icon="Search" @click="handleSuppressSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleSuppressReset">重置</el-button>
    </div>

    <template v-if="activeTab !== 'SUPPRESS'">
      <el-table
        v-loading="alarmLoading"
        :data="alarmRecords"
        :empty-text="activeTab === 'REALTIME' ? '暂无实时告警' : '暂无历史告警'"
        class="alarm-table"
      >
        <el-table-column prop="deviceName" label="设备名" min-width="150" />
        <el-table-column label="告警内容" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.alarmContent }}</span>
            <el-tag v-if="row.suppressed" size="small" type="info" effect="plain" class="alarm-table__tag">
              曾被抑制
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="告警类型" width="110" align="center">
          <template #default="{ row }">{{ row.alarmTypeLabel }}</template>
        </el-table-column>
        <el-table-column label="告警级别" width="110" align="center">
          <template #default="{ row }">
            <span class="alarm-level" :class="`alarm-level--${row.alarmLevel.toLowerCase()}`">
              <span class="alarm-level__dot" aria-hidden="true"></span>
              {{ row.alarmLevelLabel }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          v-if="activeTab === 'HISTORY'"
          label="处理留痕"
          min-width="200"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span v-if="row.handleRemark">{{ row.handleRemark }}</span>
            <span v-else-if="row.confirmTime">确认于 {{ row.confirmTime }}</span>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="alarmTime" label="告警时间" width="170" align="center" />
        <el-table-column
          v-if="activeTab === 'REALTIME'"
          label="操作"
          width="180"
          align="center"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :disabled="!canHandle || row.status !== 'UNHANDLED'"
              @click="handleConfirm(row)"
            >
              确认
            </el-button>
            <el-button link type="warning" :disabled="!canHandle" @click="openSuppress(row)">
              抑制
            </el-button>
            <el-button link type="danger" :disabled="!canHandle" @click="handleIgnore(row)">
              忽略
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-if="activeTab === 'REALTIME'"
        v-model:page-num="realtimeQuery.pageNum"
        v-model:page-size="realtimeQuery.pageSize"
        :total="realtimeTotal"
        @change="loadRealtime"
      />
      <TablePagination
        v-else
        v-model:page-num="historyQuery.pageNum"
        v-model:page-size="historyQuery.pageSize"
        :total="historyTotal"
        @change="loadHistory"
      />
    </template>

    <template v-else>
      <el-table
        v-loading="suppressLoading"
        :data="suppressRecords"
        empty-text="暂无抑制记录"
        class="alarm-table"
      >
        <el-table-column prop="deviceName" label="设备名" min-width="150" />
        <el-table-column label="抑制范围" min-width="230">
          <template #default="{ row }">
            <span>{{ row.scopeLabel }}</span>
            <div v-if="row.alarmId" class="alarm-table__suppress-alarm">
              {{ row.alarmNo }} · {{ row.alarmContent }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="suppressReason" label="抑制原因" min-width="220" show-overflow-tooltip />
        <el-table-column prop="effectiveStart" label="生效开始" width="170" align="center" />
        <el-table-column prop="effectiveEnd" label="生效结束" width="170" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="suppressTagType(row.status, row.statusLabel)" effect="plain">
              {{ row.statusLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="110" align="center" />
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-button v-if="row.cancellable" link type="danger" :disabled="!canHandle" @click="handleCancelSuppress(row)">
              取消
            </el-button>
            <span v-else>--</span>
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:page-num="suppressQuery.pageNum"
        v-model:page-size="suppressQuery.pageSize"
        :total="suppressTotal"
        @change="loadSuppressions"
      />
    </template>

    <AlarmSuppressDialog
      v-model="suppressDialogVisible"
      :loading="suppressSaving"
      :alarm="suppressAlarm"
      @confirm="submitSuppress"
    />
  </section>
</template>

<script setup lang="ts">
/**
 * 报警记录页：六项统计、实时/抑制/历史三页签，确认、忽略与抑制动作。
 * 实时列表与顶部铃铛使用同一口径：未被生效期内抑制规则覆盖的未处理/处理中告警。
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import TablePagination from '@/components/table/TablePagination.vue'
import AlarmStatsCards from '@/views/ops/alarm/components/AlarmStatsCards.vue'
import AlarmSuppressDialog from '@/views/ops/alarm/components/AlarmSuppressDialog.vue'
import {
  cancelAlarmSuppression,
  confirmAlarm,
  createAlarmSuppression,
  getAlarmStats,
  getAlarmSuppressions,
  getHistoryAlarms,
  getRealtimeAlarms,
  ignoreAlarm
} from '@/api/alarm'
import { usePagedQuery } from '@/composables/usePagedQuery'
import { useAlarmStore } from '@/stores/alarm'
import { useUserStore } from '@/stores/user'
import type {
  AlarmLevelCode,
  AlarmPageQuery,
  AlarmRecord,
  AlarmStats,
  AlarmSuppressQuery,
  AlarmSuppressRecord,
  AlarmSuppressPayload,
  AlarmTypeCode
} from '@/types/alarm'

const ALARM_TYPE_OPTIONS: Array<{ value: AlarmTypeCode; label: string }> = [
  { value: 'THRESHOLD', label: '阈值管理' },
  { value: 'STATE', label: '状态管理' },
  { value: 'COMMUNICATION', label: '通讯异常' },
  { value: 'SYSTEM', label: '系统告警' }
]

const ALARM_LEVEL_OPTIONS: Array<{ value: AlarmLevelCode; label: string }> = [
  { value: 'CRITICAL', label: '严重' },
  { value: 'MAJOR', label: '重要' },
  { value: 'MINOR', label: '次要' },
  { value: 'INFO', label: '提示' }
]

const userStore = useUserStore()
const alarmStore = useAlarmStore()
const canHandle = computed(() => userStore.hasPermission('ops:alarm:handle'))

const activeTab = ref<'REALTIME' | 'SUPPRESS' | 'HISTORY'>('REALTIME')

const filter = reactive<{
  deviceName: string
  alarmType: AlarmTypeCode | ''
  alarmLevel: AlarmLevelCode | ''
}>({
  deviceName: '',
  alarmType: '',
  alarmLevel: ''
})

const dateRange = ref<[string, string] | null>(null)

const realtimeQuery = reactive<AlarmPageQuery>({ pageNum: 1, pageSize: 10 })
const historyQuery = reactive<AlarmPageQuery>({ pageNum: 1, pageSize: 10 })

const {
  records: realtimeRecords,
  total: realtimeTotal,
  loading: realtimeLoading,
  load: loadRealtime,
  search: searchRealtime
} = usePagedQuery(realtimeQuery, (params) => getRealtimeAlarms(params))

const {
  records: historyRecords,
  total: historyTotal,
  loading: historyLoading,
  load: loadHistory,
  search: searchHistory
} = usePagedQuery(historyQuery, (params) => getHistoryAlarms(params))

const suppressDeviceName = ref('')
const suppressQuery = reactive<AlarmSuppressQuery>({ pageNum: 1, pageSize: 10 })
const {
  records: suppressRecords,
  total: suppressTotal,
  loading: suppressLoading,
  load: loadSuppressions,
  search: searchSuppressions
} = usePagedQuery(suppressQuery, (params) => getAlarmSuppressions(params))

const alarmRecords = computed(() => (activeTab.value === 'REALTIME' ? realtimeRecords.value : historyRecords.value))
const alarmLoading = computed(() => (activeTab.value === 'REALTIME' ? realtimeLoading.value : historyLoading.value))

const stats = ref<AlarmStats>({
  todayHandled: 0,
  todayTotal: 0,
  todayProcessing: 0,
  handled: 0,
  total: 0,
  processing: 0
})

const suppressDialogVisible = ref(false)
const suppressSaving = ref(false)
const suppressAlarm = ref<AlarmRecord | null>(null)

function handleTabChange(): void {
  void loadActiveTab()
}

async function loadActiveTab(): Promise<void> {
  if (activeTab.value === 'REALTIME') {
    await loadRealtime()
  } else if (activeTab.value === 'HISTORY') {
    await loadHistory()
  } else {
    await loadSuppressions()
  }
}

function syncAlarmQuery(query: AlarmPageQuery): void {
  query.deviceName = filter.deviceName.trim() || undefined
  query.alarmType = filter.alarmType || undefined
  query.alarmLevel = filter.alarmLevel || undefined
  query.startDate = dateRange.value?.[0]
  query.endDate = dateRange.value?.[1]
}

function handleAlarmSearch(): void {
  syncAlarmQuery(realtimeQuery)
  syncAlarmQuery(historyQuery)
  if (activeTab.value === 'REALTIME') {
    void searchRealtime()
  } else if (activeTab.value === 'HISTORY') {
    void searchHistory()
  }
}

function handleAlarmReset(): void {
  filter.deviceName = ''
  filter.alarmType = ''
  filter.alarmLevel = ''
  dateRange.value = null
  handleAlarmSearch()
}

function handleDateChange(value: unknown): void {
  dateRange.value = Array.isArray(value) && value.length === 2
    ? [String(value[0]), String(value[1])]
    : null
}

function handleSuppressSearch(): void {
  suppressQuery.deviceName = suppressDeviceName.value.trim() || undefined
  void searchSuppressions()
}

function handleSuppressReset(): void {
  suppressDeviceName.value = ''
  handleSuppressSearch()
}

async function loadStats(): Promise<void> {
  try {
    stats.value = await getAlarmStats()
  } catch {
    // 统计失败不阻塞列表，保留上一次数值；全局拦截器已提示
  }
}

async function refreshAfterAction(): Promise<void> {
  await Promise.all([loadActiveTab(), loadStats(), alarmStore.refreshUnprocessedCount()])
}

async function handleConfirm(row: AlarmRecord): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `确认告警「${row.alarmContent}」？确认后状态变为处理中。`,
      '确认告警',
      { type: 'warning', confirmButtonText: '确认', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await confirmAlarm(row.id)
    ElMessage.success('告警已确认')
    await refreshAfterAction()
  } catch {
    // 状态已被其他请求改变时由服务端拒绝，错误提示已由拦截器展示
  }
}

async function handleIgnore(row: AlarmRecord): Promise<void> {
  let remark = ''
  try {
    const result = await ElMessageBox.prompt('可填写忽略原因，留空按“人工忽略”记录。', '忽略告警', {
      confirmButtonText: '忽略',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '选填',
      inputValidator: () => true
    })
    remark = (result as { value?: string }).value?.trim() ?? ''
  } catch {
    return
  }
  try {
    await ignoreAlarm(row.id, remark)
    ElMessage.success('告警已忽略')
    await refreshAfterAction()
  } catch {
    // 已处理或已忽略的告警不能重复忽略
  }
}

function openSuppress(row: AlarmRecord): void {
  suppressAlarm.value = row
  suppressDialogVisible.value = true
}

async function submitSuppress(payload: AlarmSuppressPayload): Promise<void> {
  suppressSaving.value = true
  try {
    await createAlarmSuppression(payload)
    ElMessage.success('抑制已生效，该范围内的实时提醒已暂停')
    suppressDialogVisible.value = false
    await refreshAfterAction()
  } catch {
    // 参数或状态冲突由服务端拒绝，保留弹窗供修正
  } finally {
    suppressSaving.value = false
  }
}

async function handleCancelSuppress(row: AlarmSuppressRecord): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `取消对「${row.deviceName}」的抑制？取消后仍活跃的告警会重新出现在实时列表。`,
      '取消抑制',
      { type: 'warning', confirmButtonText: '取消抑制', cancelButtonText: '返回' }
    )
  } catch {
    return
  }
  try {
    await cancelAlarmSuppression(row.id)
    ElMessage.success('抑制已取消')
    await refreshAfterAction()
  } catch {
    // 已过期或已取消的抑制由服务端拒绝
  }
}

function statusTagType(status: AlarmRecord['status']): 'danger' | 'warning' | 'success' | 'info' {
  switch (status) {
    case 'UNHANDLED':
      return 'danger'
    case 'PROCESSING':
      return 'warning'
    case 'HANDLED':
      return 'success'
    default:
      return 'info'
  }
}

function suppressTagType(
  status: AlarmSuppressRecord['status'],
  label: string
): 'warning' | 'success' | 'info' {
  if (status === 'CANCELLED' || status === 'EXPIRED') {
    return 'info'
  }
  return label === '待生效' ? 'warning' : 'success'
}

onMounted(() => {
  void loadRealtime()
  void loadStats()
  void alarmStore.refreshUnprocessedCount()
})
</script>

<style scoped>
.alarm-page {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.alarm-page__head {
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.alarm-page__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.alarm-tabs {
  margin-top: 10px;
}

.alarm-filter {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin: 4px 0 16px;
}

.alarm-filter__device {
  width: 190px;
}

.alarm-filter__select {
  width: 160px;
}

.alarm-filter__date {
  width: 300px;
}

.alarm-level {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.alarm-level__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--td-color-text-tertiary);
}

.alarm-level--critical {
  color: var(--td-color-danger);
}

.alarm-level--critical .alarm-level__dot {
  background: var(--td-color-danger);
}

.alarm-level--major .alarm-level__dot {
  background: var(--td-color-warning);
}

.alarm-level--minor .alarm-level__dot {
  background: var(--td-color-primary);
}

.alarm-table__tag {
  margin-left: 8px;
}

.alarm-table__suppress-alarm {
  margin-top: 4px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
