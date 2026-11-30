<template>
  <section v-loading="loading" class="efficiency-card">
    <header class="efficiency-card__head">
      <h2 class="efficiency-card__title">能效监测</h2>
      <span class="efficiency-card__tag">区间能效</span>
    </header>

    <div class="scop">
      <div class="scop__row">
        <span class="scop__label">SCOP</span>
        <strong class="scop__value">{{ formatRatio(data?.scop) }}</strong>
      </div>
      <div class="scop__meter" aria-hidden="true">
        <span class="scop__meter-fill" :style="{ width: `${scopPercent}%` }"></span>
      </div>
      <div class="scop__meta">
        <span>未改进 {{ formatRatio(data?.scopBaseline) }}</span>
        <span>行业均值 {{ formatRatio(data?.scopIndustryAvg) }}</span>
        <span>先进 {{ formatRatio(data?.scopIndustryAdvanced) }}</span>
      </div>
    </div>

    <div class="efficiency-grid">
      <div class="efficiency-item">
        <span class="efficiency-item__label">热泵机组</span>
        <span class="efficiency-item__value">
          {{ formatRatio(data?.heatPumpCop) }}<em>COP</em>
        </span>
        <span class="efficiency-item__bench">
          基准 {{ formatRatio(data?.heatPumpCopIndustryAvg) }} · 先进
          {{ formatRatio(data?.heatPumpCopIndustryAdvanced) }}
        </span>
        <span class="efficiency-item__power">平均 {{ formatPower(data?.heatPumpPowerKw) }} kW</span>
      </div>

      <div class="efficiency-item">
        <span class="efficiency-item__label">电锅炉</span>
        <span class="efficiency-item__value">
          {{ formatPercent(data?.boilerEfficiency) }}<em>%</em>
        </span>
        <span class="efficiency-item__bench">
          基准 {{ formatPercent(data?.boilerEfficiencyIndustryAvg) }}% · 先进
          {{ formatPercent(data?.boilerEfficiencyIndustryAdvanced) }}%
        </span>
        <span class="efficiency-item__power">平均 {{ formatPower(data?.boilerPowerKw) }} kW</span>
      </div>
    </div>

    <footer class="efficiency-card__foot">
      <span v-if="data?.healthAssessDate">效率取 {{ data.healthAssessDate }} 健康评估</span>
      <span v-else>效率取最新设备健康评估</span>
      <span v-if="data?.benchmarkYear">基准年份 {{ data.benchmarkYear }}</span>
    </footer>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { OverviewEfficiency } from '@/types/overview'

const props = withDefaults(defineProps<{
  data: OverviewEfficiency | null
  loading?: boolean
}>(), {
  loading: false
})

/**
 * SCOP 进度条以行业先进值的 1.2 倍为满格，避免实际值超过先进值时溢出。
 */
const scopPercent = computed(() => {
  const actual = props.data?.scop ?? 0
  const advanced = props.data?.scopIndustryAdvanced ?? 0
  const ceiling = advanced > 0 ? advanced * 1.2 : Math.max(actual, 1)
  return Math.min(Math.max((actual / ceiling) * 100, 0), 100)
})

function formatRatio(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 2
  })
}

function formatPercent(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return (Number(value) * 100).toFixed(1)
}

function formatPower(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 1
  })
}
</script>

<style scoped>
.efficiency-card {
  padding: 13px 16px 12px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.efficiency-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.efficiency-card__title {
  font-size: 14px;
  font-weight: 650;
  color: var(--td-color-text);
}

.efficiency-card__tag {
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--td-color-primary-light);
  font-size: 11px;
  color: var(--td-color-primary-dark);
}

.scop {
  margin-top: 10px;
  padding: 10px 12px;
  border-radius: var(--td-radius-sm);
  background: linear-gradient(135deg, #f4f7ff 0%, #f8fafc 100%);
}

.scop__row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.scop__label {
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: var(--td-color-text-tertiary);
}

.scop__value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.1;
  color: var(--td-color-text);
}

.scop__meter {
  height: 6px;
  margin-top: 7px;
  overflow: hidden;
  border-radius: 999px;
  background: #e4e7ec;
}

.scop__meter-fill {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #2f6bff, #17b26a);
  transition: width 0.3s ease;
}

.scop__meta {
  display: flex;
  justify-content: space-between;
  gap: 6px;
  margin-top: 7px;
  font-size: 10px;
  color: var(--td-color-text-tertiary);
}

.efficiency-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  margin-top: 10px;
}

.efficiency-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
  padding: 9px 10px;
  border-radius: var(--td-radius-sm);
  background: #f8fafc;
}

.efficiency-item__label {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.efficiency-item__value {
  font-size: 20px;
  font-weight: 700;
  line-height: 1.15;
  color: var(--td-color-text);
}

.efficiency-item__value em {
  margin-left: 3px;
  font-size: 10px;
  font-style: normal;
  font-weight: 500;
  color: var(--td-color-text-tertiary);
}

.efficiency-item__bench {
  overflow: hidden;
  font-size: 10px;
  color: var(--td-color-text-tertiary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.efficiency-item__power {
  font-size: 10px;
  color: var(--td-color-primary-dark);
}

.efficiency-card__foot {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 9px;
  font-size: 10px;
  color: var(--td-color-text-tertiary);
}
</style>
