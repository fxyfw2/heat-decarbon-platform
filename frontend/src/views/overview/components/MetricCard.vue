<template>
  <section v-loading="loading" class="metric-card">
    <header class="metric-card__head">
      <h2 class="metric-card__title">{{ title }}</h2>
      <el-radio-group :model-value="period" size="small" @change="handlePeriod">
        <el-radio-button value="DAY">日</el-radio-button>
        <el-radio-button value="MONTH">月</el-radio-button>
        <el-radio-button value="YEAR">年</el-radio-button>
      </el-radio-group>
    </header>

    <div class="metric-card__total">
      <span class="metric-card__total-label">合计</span>
      <strong class="metric-card__total-value" :class="{ 'is-negative': (total ?? 0) < 0 }">
        {{ format(total) }}
      </strong>
      <span class="metric-card__unit">{{ unit }}</span>
    </div>

    <div
      class="metric-card__items"
      :style="{ gridTemplateColumns: `repeat(${items.length}, minmax(0, 1fr))` }"
    >
      <div v-for="item in items" :key="item.label" class="metric-item">
        <span class="metric-item__label">{{ item.label }}</span>
        <span class="metric-item__value" :class="{ 'is-negative': (item.value ?? 0) < 0 }">
          {{ format(item.value) }}<em>{{ item.unit }}</em>
        </span>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { OverviewPeriod } from '@/types/overview'

interface MetricItem {
  label: string
  value: number | null
  unit: string
}

const props = withDefaults(defineProps<{
  title: string
  total: number | null
  unit: string
  items: MetricItem[]
  period: OverviewPeriod
  loading?: boolean
}>(), {
  loading: false
})

const emit = defineEmits<{
  'update:period': [OverviewPeriod]
}>()

function format(value: number | null | undefined): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) {
    return '—'
  }
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 1
  })
}

function handlePeriod(value: string | number | boolean | undefined): void {
  const next = value as OverviewPeriod
  if (next !== props.period) {
    emit('update:period', next)
  }
}
</script>

<style scoped>
.metric-card {
  padding: 13px 16px 14px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.metric-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.metric-card__title {
  font-size: 14px;
  font-weight: 650;
  color: var(--td-color-text);
}

.metric-card__head :deep(.el-radio-group) {
  flex-shrink: 0;
}

.metric-card__head :deep(.el-radio-button__inner) {
  padding: 4px 9px;
  font-size: 12px;
}

.metric-card__total {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-top: 6px;
}

.metric-card__total-label {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.metric-card__total-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -0.01em;
  color: var(--td-color-text);
}

.metric-card__unit {
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.metric-card__items {
  display: grid;
  gap: 6px;
  margin-top: 10px;
}

.metric-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
  padding: 7px 8px;
  border-radius: var(--td-radius-sm);
  background: #f8fafc;
}

.metric-item__label {
  overflow: hidden;
  font-size: 11px;
  color: var(--td-color-text-tertiary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.metric-item__value {
  font-size: 15px;
  font-weight: 650;
  color: var(--td-color-text);
  white-space: nowrap;
}

.metric-item__value em {
  margin-left: 2px;
  font-size: 10px;
  font-style: normal;
  font-weight: 500;
  color: var(--td-color-text-tertiary);
}

.is-negative {
  color: var(--td-color-danger);
}
</style>
