<template>
  <section class="workorder-page">
    <header class="workorder-page__head">
      <h1 class="workorder-page__title">维保工单</h1>
    </header>

    <WorkOrderStatsCards :stats="stats" />

    <div class="workorder-toolbar">
      <el-tabs v-model="activeSource" class="workorder-toolbar__tabs" @tab-change="handleSourceChange">
        <el-tab-pane label="全部" name="ALL" />
        <el-tab-pane label="手动" name="MANUAL" />
        <el-tab-pane label="健康预警" name="HEALTH_WARNING" />
        <el-tab-pane label="告警转工单" name="ALARM_CONVERT" />
      </el-tabs>
      <el-button
        v-if="canManage"
        type="primary"
        :icon="Plus"
        class="workorder-toolbar__create"
        @click="openCreate"
      >
        新增工单
      </el-button>
    </div>

    <div v-loading="boardLoading" class="workorder-board">
      <section
        v-for="column in columns"
        :key="column.status"
        class="workorder-column"
        :class="`workorder-column--${column.tone}`"
      >
        <header class="workorder-column__head">
          <span class="workorder-column__dot" aria-hidden="true"></span>
          <span class="workorder-column__title">{{ column.label }}</span>
          <span class="workorder-column__count">{{ column.records.length }}</span>
        </header>
        <div class="workorder-column__body">
          <WorkOrderCard
            v-for="record in column.records"
            :key="record.id"
            :record="record"
            @select="openDetail(record)"
          />
          <div v-if="column.records.length === 0" class="workorder-column__empty">
            {{ column.emptyText }}
          </div>
        </div>
      </section>
    </div>

    <WorkOrderCreateDialog
      v-model="createDialogVisible"
      :loading="createSaving"
      :devices="devices"
      @confirm="submitCreate"
    />

    <WorkOrderDetailDrawer
      v-model="detailVisible"
      :order-id="activeOrderId"
      :can-manage="canManage"
      @changed="handleDetailChanged"
    />
  </section>
</template>

<script setup lang="ts">
/**
 * 维保工单页：四项统计、来源页签与四列看板。
 * 看板一次取回来源筛选后的全部工单，前端按状态分列，列头计数与卡片数量同源；
 * 手动建单成功后切回“全部”并刷新看板与统计。
 */
import { computed, onMounted, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import WorkOrderCard from '@/views/ops/workorder/components/WorkOrderCard.vue'
import WorkOrderCreateDialog from '@/views/ops/workorder/components/WorkOrderCreateDialog.vue'
import WorkOrderDetailDrawer from '@/views/ops/workorder/components/WorkOrderDetailDrawer.vue'
import WorkOrderStatsCards from '@/views/ops/workorder/components/WorkOrderStatsCards.vue'
import {
  createWorkOrder,
  getWorkOrderBoard,
  getWorkOrderDevices,
  getWorkOrderStats
} from '@/api/workorder'
import { useUserStore } from '@/stores/user'
import type { DeviceOption } from '@/types/device'
import type {
  WorkOrderCreatePayload,
  WorkOrderRecord,
  WorkOrderSourceCode,
  WorkOrderStats
} from '@/types/workorder'

type SourceTab = 'ALL' | WorkOrderSourceCode

interface BoardColumn {
  status: WorkOrderRecord['status']
  label: string
  tone: string
  emptyText: string
}

const COLUMN_DEFS: BoardColumn[] = [
  { status: 'PENDING', label: '待接单', tone: 'pending', emptyText: '暂无待接单工单' },
  { status: 'PROCESSING', label: '处理中', tone: 'processing', emptyText: '暂无处理中工单' },
  {
    status: 'PENDING_ACCEPTANCE',
    label: '待验收',
    tone: 'acceptance',
    emptyText: '暂无待验收工单'
  },
  { status: 'CLOSED', label: '已闭环', tone: 'closed', emptyText: '暂无已闭环工单' }
]

const userStore = useUserStore()
const canManage = computed(() => userStore.hasPermission('ops:workorder:manage'))

const activeSource = ref<SourceTab>('ALL')
const records = ref<WorkOrderRecord[]>([])
const boardLoading = ref(false)

const stats = ref<WorkOrderStats>({
  statMonth: '',
  monthTotal: 0,
  closedRate: 0,
  avgCostHours: null,
  overdueCount: 0
})

const devices = ref<DeviceOption[]>([])
const createDialogVisible = ref(false)
const createSaving = ref(false)
const detailVisible = ref(false)
const activeOrderId = ref<number | null>(null)

const columns = computed(() => COLUMN_DEFS.map((column) => ({
  ...column,
  records: records.value.filter((record) => record.status === column.status)
})))

async function loadBoard(): Promise<void> {
  boardLoading.value = true
  try {
    records.value = await getWorkOrderBoard(
      activeSource.value === 'ALL' ? {} : { source: activeSource.value }
    )
  } catch {
    records.value = []
  } finally {
    boardLoading.value = false
  }
}

async function loadStats(): Promise<void> {
  try {
    stats.value = await getWorkOrderStats()
  } catch {
    // 统计失败不阻塞看板，保留上一次数值；全局拦截器已提示
  }
}

async function loadDevices(): Promise<void> {
  try {
    devices.value = await getWorkOrderDevices()
  } catch {
    devices.value = []
  }
}

function handleSourceChange(name: string | number): void {
  activeSource.value = String(name) as SourceTab
  void loadBoard()
}

function openCreate(): void {
  if (!canManage.value) {
    return
  }
  createDialogVisible.value = true
}

function openDetail(record: WorkOrderRecord): void {
  activeOrderId.value = record.id
  detailVisible.value = true
}

async function handleDetailChanged(): Promise<void> {
  await Promise.all([loadBoard(), loadStats()])
}

async function submitCreate(payload: WorkOrderCreatePayload): Promise<void> {
  createSaving.value = true
  try {
    const created = await createWorkOrder(payload)
    ElMessage.success(`工单 ${created.orderNo} 已创建，进入待接单列`)
    createDialogVisible.value = false
    activeSource.value = 'ALL'
    await Promise.all([loadBoard(), loadStats()])
  } catch {
    // 设备或参数校验失败由服务端拒绝，保留弹窗供修正
  } finally {
    createSaving.value = false
  }
}

onMounted(() => {
  void loadBoard()
  void loadStats()
  void loadDevices()
})
</script>

<style scoped>
.workorder-page {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.workorder-page__head {
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.workorder-page__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.workorder-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 10px;
}

.workorder-toolbar__tabs {
  min-width: 0;
}

.workorder-toolbar__create {
  flex: none;
  margin-bottom: 12px;
}

.workorder-board {
  display: grid;
  grid-template-columns: repeat(4, minmax(250px, 1fr));
  gap: 16px;
  height: calc(100vh - 392px);
  min-height: 460px;
  margin-top: 16px;
  overflow-x: auto;
}

.workorder-column {
  display: flex;
  flex-direction: column;
  min-width: 0;
  padding: 12px;
  border: 1px solid var(--td-color-border-light);
  border-radius: var(--td-radius-md);
  background: #f8fafc;
}

.workorder-column__head {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 2px 4px 12px;
}

.workorder-column__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--td-color-text-tertiary);
}

.workorder-column__title {
  font-size: 14px;
  font-weight: 650;
  color: var(--td-color-text);
}

.workorder-column__count {
  margin-left: auto;
  min-width: 24px;
  padding: 1px 8px;
  border-radius: 999px;
  background: #eef2f7;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
  color: var(--td-color-text-secondary);
}

.workorder-column--pending .workorder-column__dot {
  background: #8a94a6;
}

.workorder-column--processing .workorder-column__dot {
  background: var(--td-color-warning);
}

.workorder-column--acceptance .workorder-column__dot {
  background: var(--td-color-primary);
}

.workorder-column--closed .workorder-column__dot {
  background: #1fbf75;
}

.workorder-column--processing {
  background: #fffaf2;
}

.workorder-column--acceptance {
  background: #f6f9ff;
}

.workorder-column--closed {
  background: #f5fcf8;
}

.workorder-column__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 12px;
  min-height: 0;
  padding: 0 2px 2px;
  overflow-y: auto;
}

.workorder-column__empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 120px;
  padding: 24px 12px;
  border: 1px dashed var(--td-color-border);
  border-radius: var(--td-radius-md);
  font-size: 13px;
  color: var(--td-color-text-tertiary);
}

@media (max-width: 1280px) {
  .workorder-board {
    grid-template-columns: repeat(4, minmax(240px, 1fr));
  }
}
</style>
