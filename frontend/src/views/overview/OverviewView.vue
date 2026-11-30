<template>
  <section class="overview">
    <div class="overview__scene">
      <header class="scene__header">
        <div class="scene__status">
          <span class="scene__dot" aria-hidden="true"></span>
          <div class="scene__status-text">
            <strong>{{ runModeText }}运行中</strong>
            <span class="scene__period">{{ periodText }}</span>
          </div>
        </div>

        <ModeSwitcher
          :run-mode="appStore.runMode"
          :adjust-mode="appStore.adjustMode"
          :can-switch="canSwitchMode"
          :switching="switching"
          @switch-run-mode="handleRunModeChange"
          @switch-adjust-mode="handleAdjustModeChange"
        />
      </header>

      <div class="scene__canvas">
        <div class="scene__grid" aria-hidden="true"></div>
        <div class="scene__placeholder">
          <el-icon class="scene__icon"><Box /></el-icon>
          <h1 class="scene__title">3D 工艺流程组态</h1>
          <p class="scene__desc">
            三维场景、设备状态着色与实时测点标注将在后续版本接入，本页先保留分栏比例与承载区域。
          </p>
          <div class="scene__facts">
            <span>热泵机房</span>
            <span>电极蒸汽锅炉</span>
            <span>蓄热水罐</span>
            <span>换热与管网</span>
          </div>
        </div>

        <footer class="scene__footer">
          <button
            v-if="canViewAlarm"
            type="button"
            class="alarm-link"
            :class="{ 'alarm-link--active': alarmStore.unprocessedCount > 0 }"
            @click="goAlarm"
          >
            <el-icon><Bell /></el-icon>
            <span>{{ alarmStore.unprocessedCount > 0 ? `${alarmStore.unprocessedCount} 条未处理告警` : '暂无未处理告警' }}</span>
            <span class="alarm-link__action">前往处置</span>
          </button>
          <span v-else class="scene__meta">告警入口按角色权限展示</span>
          <span class="scene__meta">数据统计至 {{ overview?.anchorDate || '—' }}</span>
        </footer>
      </div>
    </div>

    <aside class="overview__cards">
      <MetricCard
        title="节能"
        :total="overview?.saving.totalTce ?? null"
        unit="tce"
        :items="savingItems"
        :period="period"
        :loading="loading"
        @update:period="handlePeriodChange"
      />
      <MetricCard
        title="减碳"
        :total="overview?.carbon.totalT ?? null"
        unit="t"
        :items="carbonItems"
        :period="period"
        :loading="loading"
        @update:period="handlePeriodChange"
      />
      <MetricCard
        title="收益"
        :total="overview?.revenue.totalWan ?? null"
        unit="万元"
        :items="revenueItems"
        :period="period"
        :loading="loading"
        @update:period="handlePeriodChange"
      />
      <EfficiencyCard :data="efficiency" :loading="loading" />

      <div v-if="loadFailed" class="overview__error">
        <span>指标加载失败，请检查后端服务或稍后重试。</span>
        <el-button link type="primary" :loading="loading" @click="loadOverview">重试</el-button>
      </div>
    </aside>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Box } from '@element-plus/icons-vue'
import EfficiencyCard from './components/EfficiencyCard.vue'
import MetricCard from './components/MetricCard.vue'
import ModeSwitcher from './components/ModeSwitcher.vue'
import { getModeState, getOverview, switchMode } from '@/api/overview'
import { ADJUST_MODE_LABELS, RUN_MODE_LABELS } from '@/config/mode'
import { useAlarmStore } from '@/stores/alarm'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import type { AdjustModeCode, RunModeCode } from '@/types/realtime'
import type { OverviewData, OverviewPeriod } from '@/types/overview'

const router = useRouter()
const appStore = useAppStore()
const alarmStore = useAlarmStore()
const userStore = useUserStore()

const period = ref<OverviewPeriod>('DAY')
const overview = ref<OverviewData | null>(null)
const loading = ref(false)
const loadFailed = ref(false)
const switching = ref(false)

const canSwitchMode = computed(() => userStore.hasPermission('monitor:mode'))
const canViewAlarm = computed(() => userStore.hasPermission('ops:alarm'))
const runModeText = computed(() => runModeLabel(appStore.runMode))
const efficiency = computed(() => overview.value?.efficiency ?? null)

/**
 * 当前模式优先展示服务端下发的名称；目标模式不在当前状态里，回退到本地文案。
 */
function runModeLabel(code: RunModeCode): string {
  const serverLabel = appStore.runModeLabel
  if (code === appStore.runMode && serverLabel && serverLabel !== code) {
    return serverLabel
  }
  return RUN_MODE_LABELS[code]
}

function adjustModeLabel(code: AdjustModeCode): string {
  const serverLabel = appStore.adjustModeLabel
  if (code === appStore.adjustMode && serverLabel && serverLabel !== code) {
    return serverLabel
  }
  return ADJUST_MODE_LABELS[code]
}

const periodText = computed(() => (overview.value
  ? `统计区间 ${overview.value.startDate} 至 ${overview.value.endDate}`
  : '统计区间加载中'))

const savingItems = computed(() => {
  const data = overview.value?.saving
  return [
    { label: '热泵标煤折算', value: data?.heatPumpTce ?? null, unit: 'tce' },
    { label: '电锅炉标煤折算', value: data?.boilerTce ?? null, unit: 'tce' },
    { label: '管网标煤折算', value: data?.pipeTce ?? null, unit: 'tce' }
  ]
})

const carbonItems = computed(() => {
  const data = overview.value?.carbon
  return [
    { label: '热泵减碳量', value: data?.heatPumpT ?? null, unit: 't' },
    { label: '电锅炉减碳量', value: data?.boilerT ?? null, unit: 't' },
    { label: '管网减碳量', value: data?.pipeT ?? null, unit: 't' }
  ]
})

const revenueItems = computed(() => {
  const data = overview.value?.revenue
  return [
    { label: '热泵节能收益', value: data?.heatPumpWan ?? null, unit: '万元' },
    { label: '电锅炉节能收益', value: data?.boilerWan ?? null, unit: '万元' },
    { label: '管网节能收益', value: data?.pipeWan ?? null, unit: '万元' }
  ]
})

onMounted(() => {
  void loadOverview()
  void loadMode()
})

async function loadOverview(): Promise<void> {
  loading.value = true
  loadFailed.value = false
  try {
    overview.value = await getOverview(period.value)
  } catch {
    // 请求拦截器已提示失败原因，保留上一次成功数据
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

/**
 * 实时通道会持续推送模式状态；首次进入页面主动取一次，避免等待下一个推送周期。
 */
async function loadMode(): Promise<void> {
  try {
    appStore.applyModeState(await getModeState())
  } catch {
    // 实时通道仍可恢复模式状态，这里不阻断页面
  }
}

function handlePeriodChange(value: OverviewPeriod): void {
  if (value === period.value) {
    return
  }
  period.value = value
  void loadOverview()
}

async function handleRunModeChange(target: RunModeCode): Promise<void> {
  if (switching.value || target === appStore.runMode) {
    return
  }
  const confirmed = await confirmSwitch(
    '确认切换运行模式',
    `运行模式将由「${runModeText.value}」切换为「${runModeLabel(target)}」。切换后控制权立即变更，操作将记入审计日志。`
  )
  if (!confirmed) {
    return
  }
  await applySwitch(target, appStore.adjustMode)
}

async function handleAdjustModeChange(target: AdjustModeCode): Promise<void> {
  if (switching.value || target === appStore.adjustMode) {
    return
  }
  if (appStore.runMode === 'MANUAL') {
    ElMessage.warning('手动模式下调节模式不生效，请先切换到 AI 或自动模式')
    return
  }
  const confirmed = await confirmSwitch(
    '确认切换调节模式',
    `调节模式将由「${adjustModeLabel(appStore.adjustMode)}」切换为「${adjustModeLabel(target)}」，操作将记入审计日志。`
  )
  if (!confirmed) {
    return
  }
  await applySwitch(appStore.runMode, target)
}

async function applySwitch(targetRunMode: RunModeCode, targetAdjustMode: AdjustModeCode): Promise<void> {
  switching.value = true
  try {
    const state = await switchMode({ runMode: targetRunMode, adjustMode: targetAdjustMode })
    appStore.applyModeState(state)
    ElMessage.success('运行模式已更新')
  } catch {
    // 请求拦截器已提示失败原因，保持原模式
  } finally {
    switching.value = false
  }
}

async function confirmSwitch(title: string, message: string): Promise<boolean> {
  try {
    await ElMessageBox.confirm(message, title, {
      type: 'warning',
      confirmButtonText: '确认切换',
      cancelButtonText: '取消'
    })
    return true
  } catch {
    return false
  }
}

function goAlarm(): void {
  void router.push('/ops/alarm')
}
</script>

<style scoped>
.overview {
  display: grid;
  grid-template-columns: minmax(0, 1fr) clamp(320px, 24vw, 380px);
  gap: 16px;
  min-height: calc(100vh - 108px);
}

.overview__scene {
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.scene__header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px 20px;
  padding: 13px 18px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.scene__status {
  display: flex;
  align-items: center;
  gap: 10px;
}

.scene__dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: var(--td-color-success);
  box-shadow: 0 0 0 4px rgba(23, 178, 106, 0.12);
  animation: status-pulse 2.4s ease-in-out infinite;
}

.scene__status-text {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.scene__status-text strong {
  font-size: 16px;
  font-weight: 650;
  color: var(--td-color-text);
}

.scene__period {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.scene__canvas {
  position: relative;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 560px;
  padding: 32px 24px 64px;
  overflow: hidden;
  background:
    radial-gradient(circle at 50% 42%, rgba(47, 107, 255, 0.1), transparent 58%),
    linear-gradient(180deg, #fbfcff 0%, #f5f8fe 100%);
}

.scene__grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(47, 107, 255, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(47, 107, 255, 0.06) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(circle at 50% 45%, #000 20%, transparent 78%);
}

.scene__canvas::before {
  position: absolute;
  width: 54%;
  height: 46%;
  border: 1px dashed rgba(47, 107, 255, 0.22);
  border-radius: 28px;
  content: '';
  transform: rotate(-7deg);
}

.scene__canvas::after {
  position: absolute;
  width: 38%;
  height: 30%;
  border: 1px dashed rgba(247, 144, 9, 0.22);
  border-radius: 22px;
  content: '';
  transform: translate(26%, 12%) rotate(5deg);
}

.scene__placeholder {
  position: relative;
  z-index: 1;
  max-width: 430px;
  padding: 30px 34px;
  border: 1px dashed rgba(47, 107, 255, 0.34);
  border-radius: var(--td-radius-lg);
  background: rgba(255, 255, 255, 0.82);
  text-align: center;
  backdrop-filter: blur(2px);
}

.scene__icon {
  font-size: 52px;
  color: var(--td-color-primary);
  opacity: 0.85;
}

.scene__title {
  margin-top: 10px;
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.scene__desc {
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--td-color-text-secondary);
}

.scene__facts {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 6px;
  margin-top: 16px;
}

.scene__facts span {
  padding: 3px 9px;
  border: 1px solid var(--td-color-border);
  border-radius: 999px;
  background: #fff;
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.scene__footer {
  position: absolute;
  right: 18px;
  bottom: 14px;
  left: 18px;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.alarm-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 10px;
  border: 1px solid var(--td-color-border);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.9);
  font-size: 12px;
  color: var(--td-color-text-secondary);
  cursor: pointer;
  transition: border-color 0.2s ease, color 0.2s ease;
}

.alarm-link:hover {
  border-color: var(--td-color-primary);
  color: var(--td-color-primary);
}

.alarm-link--active {
  border-color: rgba(240, 68, 56, 0.35);
  color: var(--td-color-danger);
}

.alarm-link__action {
  color: var(--td-color-primary);
}

.scene__meta {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.overview__cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 0;
  padding-right: 2px;
  overflow-y: auto;
}

.overview__error {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 12px;
  border: 1px solid rgba(240, 68, 56, 0.25);
  border-radius: var(--td-radius-sm);
  background: #fef3f2;
  font-size: 12px;
  color: var(--td-color-danger);
}

@keyframes status-pulse {
  0%,
  100% {
    box-shadow: 0 0 0 4px rgba(23, 178, 106, 0.12);
  }
  50% {
    box-shadow: 0 0 0 7px rgba(23, 178, 106, 0.05);
  }
}

@media (max-width: 1440px) {
  .overview {
    grid-template-columns: minmax(0, 1fr) 330px;
  }
}

@media (max-width: 1180px) {
  .overview {
    grid-template-columns: 1fr;
  }

  .overview__cards {
    overflow: visible;
  }

  .scene__canvas {
    min-height: 440px;
  }
}
</style>
