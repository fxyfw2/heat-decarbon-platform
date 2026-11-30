<template>
  <section class="dispatch">
    <header class="dispatch__head">
      <div>
        <h1 class="dispatch__title">优化调度</h1>
        <p class="dispatch__subtitle">预测日期 {{ forecastDateText }}</p>
      </div>
      <span v-if="indicators?.forecastGeneratedAt" class="dispatch__generated">
        预测生成 {{ indicators.forecastGeneratedAt }}
      </span>
    </header>

    <div v-if="indicatorsFailed" class="dispatch__alert">
      <span>指标加载失败，请检查后端服务或稍后重试。</span>
      <el-button link type="primary" :loading="indicatorsLoading" @click="loadIndicators">重试</el-button>
    </div>
    <div v-else-if="showNoForecast" class="dispatch__alert dispatch__alert--info">
      <span>今日暂无负荷预测数据，今日热负荷与预计节省电费显示为空。</span>
    </div>

    <div v-loading="indicatorsLoading" class="dispatch__indicators">
      <IndicatorTile label="今日预测热负荷" :value="heatValue" unit="MWh" tone="primary" :icon="TrendCharts">
        <template #extra>
          <span class="dispatch__hint">{{ heatHint }}</span>
        </template>
      </IndicatorTile>

      <IndicatorTile label="预计节省电费" :value="savingValue" unit="元" tone="success" :icon="Coin">
        <template #extra>
          <span class="dispatch__hint">{{ savingHint }}</span>
        </template>
      </IndicatorTile>

      <IndicatorTile label="当前电价档" :value="priceValue" unit="元/kWh" tone="warning" :icon="PriceTag">
        <template #prefix>
          <span class="price-badge" :style="{ backgroundColor: priceBadgeColor }">{{ priceBadge }}</span>
        </template>
        <template #extra>
          <span class="dispatch__hint">{{ priceHint }}</span>
        </template>
      </IndicatorTile>

      <IndicatorTile label="蓄热水箱充热量" :value="socValue" unit="%" tone="info" :icon="Odometer">
        <template #extra>
          <el-progress :percentage="storagePercent" :stroke-width="7" :show-text="false" color="#2f6bff" />
          <span class="dispatch__hint">{{ storageHint }}</span>
        </template>
      </IndicatorTile>
    </div>

    <LoadForecastPanel
      :data="chartData"
      :loading="chartLoading"
      :failed="chartFailed"
      @retry="loadChart"
    />

    <div class="dispatch__bottom">
      <StrategyBoard
        :data="strategyData"
        :loading="strategyLoading"
        :failed="strategyFailed"
        :can-issue="canIssue"
        :issuing-id="issuingId"
        :issuing-all="issuingAll"
        @issue="handleIssue"
        @issue-all="handleIssueAll"
        @retry="loadStrategies"
      />

      <ForecastReviewPanel
        :data="review"
        :loading="reviewLoading"
        :failed="reviewFailed"
        @retry="loadReview"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Odometer, PriceTag, TrendCharts } from '@element-plus/icons-vue'
import IndicatorTile from './dispatch/components/IndicatorTile.vue'
import LoadForecastPanel from './dispatch/components/LoadForecastPanel.vue'
import StrategyBoard from './dispatch/components/StrategyBoard.vue'
import ForecastReviewPanel from './dispatch/components/ForecastReviewPanel.vue'
import {
  getDispatchIndicators,
  getDispatchStrategies,
  getForecastReview,
  getLoadForecast,
  issueAllStrategies,
  issueStrategy
} from '@/api/dispatch'
import { PRICE_TIER_COLORS } from '@/config/dispatch'
import { useUserStore } from '@/stores/user'
import type {
  DispatchIndicators,
  DispatchStrategyList,
  ForecastReview,
  LoadForecastData
} from '@/types/dispatch'
import { clampPercent, formatInteger, formatNumber, formatPrice } from '@/utils/dispatch'

const userStore = useUserStore()
const canIssue = computed(() => userStore.hasPermission('strategy:issue'))

const indicators = ref<DispatchIndicators | null>(null)
const chartData = ref<LoadForecastData | null>(null)
const strategyData = ref<DispatchStrategyList | null>(null)
const review = ref<ForecastReview | null>(null)
const indicatorsLoading = ref(true)
const chartLoading = ref(true)
const strategyLoading = ref(true)
const reviewLoading = ref(true)
const indicatorsFailed = ref(false)
const chartFailed = ref(false)
const strategyFailed = ref(false)
const reviewFailed = ref(false)
const issuingId = ref<number | null>(null)
const issuingAll = ref(false)

const forecastDateText = computed(() => indicators.value?.forecastDate ?? '—')
const showNoForecast = computed(() => indicators.value !== null && !indicators.value.hasForecast)

const heatValue = computed(() => formatNumber(indicators.value?.predictedHeatMwh ?? null, 1))
const savingValue = computed(() => formatInteger(indicators.value?.expectedSavingYuan ?? null))
const priceValue = computed(() => formatPrice(indicators.value?.currentPrice ?? null))
const socValue = computed(() => formatNumber(indicators.value?.storageChargePct ?? null, 1))
const storagePercent = computed(() => clampPercent(indicators.value?.storageChargePct ?? null))

const heatHint = computed(() => '15 分钟粒度 · 96 点')
const savingHint = computed(() => '峰谷价差口径')

const priceBadge = computed(() => indicators.value?.priceTierLabel ?? '—')
const priceBadgeColor = computed(() => {
  const data = indicators.value
  if (!data?.priceTier) {
    return '#98a2b3'
  }
  return data.currentPrice == null ? '#98a2b3' : PRICE_TIER_COLORS[data.priceTier]
})
const priceHint = computed(() => {
  const data = indicators.value
  if (!data) {
    return '电价档案加载中'
  }
  return data.priceEffectiveDate ? `生效日期 ${data.priceEffectiveDate}` : '当月无生效电价'
})
const storageHint = computed(() => {
  const data = indicators.value
  if (!data) {
    return '容量与存热量加载中'
  }
  return `容量 ${formatNumber(data.storageCapacityGj, 2)} GJ · 存热 ${formatNumber(data.storageHeatGj, 2)} GJ`
})

onMounted(() => {
  void loadIndicators()
  void loadChart()
  void loadStrategies()
  void loadReview()
})

async function loadIndicators(): Promise<void> {
  indicatorsLoading.value = true
  indicatorsFailed.value = false
  try {
    indicators.value = await getDispatchIndicators()
  } catch {
    // 请求拦截器已提示失败原因，保留上一次成功数据
    indicatorsFailed.value = true
  } finally {
    indicatorsLoading.value = false
  }
}

async function loadChart(): Promise<void> {
  chartLoading.value = true
  chartFailed.value = false
  try {
    chartData.value = await getLoadForecast()
  } catch {
    chartFailed.value = true
  } finally {
    chartLoading.value = false
  }
}

async function loadStrategies(): Promise<void> {
  strategyLoading.value = true
  strategyFailed.value = false
  try {
    strategyData.value = await getDispatchStrategies()
  } catch {
    strategyFailed.value = true
  } finally {
    strategyLoading.value = false
  }
}

async function loadReview(): Promise<void> {
  reviewLoading.value = true
  reviewFailed.value = false
  try {
    review.value = await getForecastReview()
  } catch {
    reviewFailed.value = true
  } finally {
    reviewLoading.value = false
  }
}

async function handleIssue(id: number): Promise<void> {
  const strategy = strategyData.value?.strategies.find((item) => item.id === id)
  if (!strategy) {
    return
  }
  try {
    await ElMessageBox.confirm(
      `确认下发「${strategy.strategyName}」（${strategy.periodLabel}）？下发后控制系统将按该时段执行。`,
      '确认下发策略',
      { type: 'warning', confirmButtonText: '确认下发', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  issuingId.value = id
  try {
    const result = await issueStrategy(id, newRequestId())
    ElMessage.success(result.alreadyIssued
      ? '该策略已下发，未重复创建执行记录'
      : `策略「${result.strategyName}」已下发`)
    await loadStrategies()
  } catch {
    // 请求拦截器已提示失败原因
  } finally {
    issuingId.value = null
  }
}

async function handleIssueAll(): Promise<void> {
  const pendingCount = strategyData.value?.pendingCount ?? 0
  if (pendingCount === 0) {
    ElMessage.info('没有待下发的策略')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确认一键下发全部 ${pendingCount} 条待确认策略（共 ${strategyData.value?.total ?? pendingCount} 条）？已下发的策略将被跳过。`,
      '一键全部下发',
      { type: 'warning', confirmButtonText: '全部下发', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  issuingAll.value = true
  try {
    const result = await issueAllStrategies(newRequestId(), strategyData.value?.date)
    if (result.issuedCount === 0) {
      ElMessage.info(result.message)
    } else {
      ElMessage.success(result.message)
    }
    await loadStrategies()
  } catch {
    // 请求拦截器已提示失败原因
  } finally {
    issuingAll.value = false
  }
}

/**
 * 每次确认下发都生成新的幂等请求号；服务端与 request_id 列均为 64 位，优先用 UUID。
 */
function newRequestId(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID()
  }
  return `${Date.now()}-${Math.random().toString(36).slice(2, 10)}`
}
</script>

<style scoped>
.dispatch {
  min-height: calc(100vh - 108px);
  padding: 20px 24px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.dispatch__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.dispatch__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.dispatch__subtitle {
  margin-top: 2px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.dispatch__generated {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.dispatch__alert {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 14px;
  padding: 8px 12px;
  border: 1px solid #fecdca;
  border-radius: var(--td-radius-sm);
  background: #fef3f2;
  font-size: 12px;
  color: #b42318;
}

.dispatch__alert--info {
  border-color: #d1e9ff;
  background: #eff8ff;
  color: #175cd3;
}

.dispatch__indicators {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin: 16px 0 14px;
}

.price-badge {
  display: inline-flex;
  align-items: center;
  padding: 1px 7px;
  border-radius: 4px;
  color: #fff;
  font-size: 12px;
  line-height: 18px;
}

.dispatch__hint {
  overflow: hidden;
  font-size: 11px;
  color: var(--td-color-text-tertiary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dispatch__bottom {
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(0, 1fr);
  gap: 14px;
  margin-top: 14px;
}

@media (max-width: 1200px) {
  .dispatch__indicators {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .dispatch__bottom {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 640px) {
  .dispatch__indicators {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
