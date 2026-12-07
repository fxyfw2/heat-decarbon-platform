<template>
  <section class="health-page">
    <header class="health-page__head">
      <div class="health-page__heading">
        <h1 class="health-page__title">设备健康</h1>
        <p class="health-page__subtitle">
          每日按运行时长、启停次数、效率劣化与振动电流加权评分，低于阈值的设备置顶预警。
        </p>
      </div>
      <div class="health-page__legend">
        <span><i class="health-page__dot health-page__dot--green"></i>健康 ≥85</span>
        <span>
          <i class="health-page__dot health-page__dot--yellow"></i>
          关注 {{ summary.lowScoreThreshold }}-85
        </span>
        <span>
          <i class="health-page__dot health-page__dot--red"></i>
          预警 &lt; {{ summary.lowScoreThreshold }}
        </span>
      </div>
    </header>

    <HealthStatsCards :stats="summary" />

    <HealthWarningCards
      v-if="warnings.length"
      :records="warnings"
      :can-convert="canConvert"
      @detail="openDetail"
      @convert="openConvert"
    />

    <div class="health-toolbar">
      <el-tabs v-model="activeTab" class="health-toolbar__tabs" @tab-change="handleTypeChange">
        <el-tab-pane
          v-for="tab in HEALTH_TYPE_TABS"
          :key="tab.value || 'ALL'"
          :label="tab.label"
          :name="tab.value || 'ALL'"
        />
      </el-tabs>
      <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="records"
      row-key="deviceId"
      empty-text="暂无设备健康评估"
      class="health-table"
      :default-sort="{ prop: 'healthScore', order: 'ascending' }"
    >
      <el-table-column label="设备名称" min-width="190">
        <template #default="{ row }">
          <div class="health-table__device">
            <span class="health-table__name">{{ row.deviceName }}</span>
            <span class="health-table__meta">{{ row.typeName }} · {{ row.deviceCode }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="型号" width="140">
        <template #default="{ row }">{{ row.model || '--' }}</template>
      </el-table-column>
      <el-table-column label="安装日期" width="110" align="center">
        <template #default="{ row }">{{ row.installDate || '--' }}</template>
      </el-table-column>
      <el-table-column prop="runningHours" label="运行时长 (h)" width="130" align="right" sortable>
        <template #default="{ row }">{{ formatRunningHours(row.runningHours) }}</template>
      </el-table-column>
      <el-table-column prop="startStopCount" label="启停次数" width="110" align="right" sortable>
        <template #default="{ row }">{{ row.startStopCount ?? '—' }}</template>
      </el-table-column>
      <el-table-column prop="healthScore" label="健康分" min-width="190" sortable>
        <template #default="{ row }">
          <HealthScoreBar :score="row.healthScore" :band="row.band" />
        </template>
      </el-table-column>
      <el-table-column label="效率 (当前/额定)" width="170" align="center">
        <template #default="{ row }">
          <span class="health-table__efficiency">
            {{ formatEfficiency(row.efficiencyCurrent, row.efficiencyRated, row.efficiencyUnit) }}
          </span>
          <span class="health-table__unit">{{ row.efficiencyUnit === 'COP' ? 'COP' : '%' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="剩余寿命 (年)" width="130" align="center">
        <template #default="{ row }">{{ formatLifeYears(row.remainingLifeYears) }}</template>
      </el-table-column>
      <el-table-column label="建议" min-width="260" show-overflow-tooltip>
        <template #default="{ row }">{{ row.suggestion || '--' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="health-page__foot">
      共 {{ records.length }} 台设备 · 评估日期 {{ summary.statDate || '--' }} ·
      数据来源：每日健康评估任务
    </footer>

    <HealthConvertDialog
      v-model="convertVisible"
      :loading="convertLoading"
      :record="convertTarget"
      @confirm="submitConvert"
    />

    <HealthDetailDrawer
      v-model="detailVisible"
      :device-id="detailDeviceId"
      :can-convert="canConvert"
      @convert="handleDetailConvert"
    />
  </section>
</template>

<script setup lang="ts">
/**
 * 设备健康页：四项统计、低分预警卡、类型筛选与健康列表。
 * 统计与列表使用同一类型筛选、同一批最新评估行；页面初始按健康分升序，风险设备优先。
 */
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import HealthConvertDialog from '@/views/ops/health/components/HealthConvertDialog.vue'
import HealthDetailDrawer from '@/views/ops/health/components/HealthDetailDrawer.vue'
import HealthScoreBar from '@/views/ops/health/components/HealthScoreBar.vue'
import HealthStatsCards from '@/views/ops/health/components/HealthStatsCards.vue'
import HealthWarningCards from '@/views/ops/health/components/HealthWarningCards.vue'
import {
  convertHealthToWorkOrder,
  getHealthList,
  getHealthSummary
} from '@/api/health'
import { HEALTH_TYPE_TABS } from '@/config/health'
import { useUserStore } from '@/stores/user'
import {
  formatEfficiency,
  formatLifeYears,
  formatRunningHours
} from '@/utils/health'
import type {
  HealthConvertPayload,
  HealthDeviceRecord,
  HealthScopeType,
  HealthSummary,
  HealthTypeCode
} from '@/types/health'

type TypeTab = 'ALL' | HealthTypeCode

const userStore = useUserStore()
const canConvert = computed(() => userStore.hasPermission('ops:health:convert'))

const activeTab = ref<TypeTab>('ALL')
const activeType = computed<HealthScopeType>(
  () => (activeTab.value === 'ALL' ? '' : activeTab.value)
)

const records = ref<HealthDeviceRecord[]>([])
const summary = ref<HealthSummary>({
  statDate: null,
  averageScore: null,
  lowScoreCount: 0,
  lowScoreThreshold: 70,
  maintenanceCount: 0,
  deviceTotal: 0,
  greenCount: 0,
  yellowCount: 0,
  redCount: 0
})
const loading = ref(false)

const warnings = computed(() => records.value.filter((record) => record.lowScoreWarning))

const detailVisible = ref(false)
const detailDeviceId = ref<number | null>(null)
const convertVisible = ref(false)
const convertTarget = ref<HealthDeviceRecord | null>(null)
const convertLoading = ref(false)

async function loadAll(): Promise<void> {
  loading.value = true
  try {
    const [list, stats] = await Promise.all([
      getHealthList(activeType.value),
      getHealthSummary(activeType.value)
    ])
    records.value = list
    summary.value = stats
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function handleTypeChange(name: string | number): void {
  activeTab.value = String(name) as TypeTab
  void loadAll()
}

function openDetail(record: HealthDeviceRecord): void {
  detailDeviceId.value = record.deviceId
  detailVisible.value = true
}

function openConvert(record: HealthDeviceRecord): void {
  convertTarget.value = record
  convertVisible.value = true
}

function handleDetailConvert(record: HealthDeviceRecord): void {
  detailVisible.value = false
  openConvert(record)
}

async function submitConvert(payload: HealthConvertPayload): Promise<void> {
  if (!convertTarget.value) {
    return
  }
  convertLoading.value = true
  try {
    const order = await convertHealthToWorkOrder(convertTarget.value.deviceId, payload)
    ElMessage.success(`工单 ${order.orderNo} 已创建，进入待接单列`)
    convertVisible.value = false
    await loadAll()
  } catch {
    // 阈值与重复派单由服务端拒绝，保留弹窗供修正
  } finally {
    convertLoading.value = false
  }
}

onMounted(() => {
  void loadAll()
})
</script>

<style scoped>
.health-page {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.health-page__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.health-page__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.health-page__subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.health-page__legend {
  display: flex;
  flex: none;
  align-items: center;
  gap: 14px;
  padding-top: 4px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.health-page__legend span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.health-page__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.health-page__dot--green {
  background: #1fbf75;
}

.health-page__dot--yellow {
  background: var(--td-color-warning);
}

.health-page__dot--red {
  background: var(--td-color-danger);
}

.health-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 10px;
}

.health-toolbar__tabs {
  min-width: 0;
}

.health-table {
  margin-top: 2px;
}

.health-table__device {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.health-table__name {
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  color: var(--td-color-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.health-table__meta {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.health-table__efficiency {
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  color: var(--td-color-text);
}

.health-table__unit {
  margin-left: 4px;
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.health-page__foot {
  padding-top: 12px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

@media (max-width: 1280px) {
  .health-page__head {
    flex-direction: column;
    gap: 8px;
  }

  .health-page__legend {
    padding-top: 0;
  }
}
</style>
