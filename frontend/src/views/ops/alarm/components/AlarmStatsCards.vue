<template>
  <div class="alarm-stats">
    <div class="alarm-stats__today">
      <div v-for="card in todayCards" :key="card.label" class="alarm-stats__mini">
        <span class="alarm-stats__value" :class="`alarm-stats__value--${card.tone}`">
          {{ card.value }}
        </span>
        <span class="alarm-stats__label">{{ card.label }}</span>
      </div>
    </div>

    <div
      v-for="card in summaryCards"
      :key="card.label"
      class="alarm-stats__card"
      :class="`alarm-stats__card--${card.tone}`"
    >
      <div class="alarm-stats__text">
        <span class="alarm-stats__value" :class="`alarm-stats__value--${card.tone}`">
          {{ card.value }}
        </span>
        <span class="alarm-stats__label">{{ card.label }}</span>
      </div>
      <el-icon class="alarm-stats__icon"><component :is="card.icon" /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 报警记录页六项统计卡：今日三项合并在首卡，其余三项各占一卡，与原型图一致。
 */
import { computed } from 'vue'
import { CircleCheckFilled, Clock, WarningFilled } from '@element-plus/icons-vue'
import type { AlarmStats } from '@/types/alarm'

const props = defineProps<{
  stats: AlarmStats
}>()

const todayCards = computed(() => [
  { label: '今日已处理', value: props.stats.todayHandled, tone: 'primary' },
  { label: '今日告警', value: props.stats.todayTotal, tone: 'danger' },
  { label: '今日处理中', value: props.stats.todayProcessing, tone: 'warning' }
])

const summaryCards = computed(() => [
  { label: '已处理告警', value: props.stats.handled, tone: 'handled', icon: CircleCheckFilled },
  { label: '设备告警', value: props.stats.total, tone: 'total', icon: WarningFilled },
  { label: '处理中', value: props.stats.processing, tone: 'processing', icon: Clock }
])
</script>

<style scoped>
.alarm-stats {
  display: grid;
  grid-template-columns: 1.7fr 1fr 1fr 1fr;
  gap: 16px;
  margin: 18px 0 8px;
}

.alarm-stats__today {
  display: flex;
  align-items: center;
  justify-content: space-around;
  gap: 12px;
  padding: 18px 20px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
}

.alarm-stats__mini {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.alarm-stats__card {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 92px;
  padding: 18px 22px;
  overflow: hidden;
  border: 1px solid transparent;
  border-radius: var(--td-radius-md);
}

.alarm-stats__card--handled {
  border-color: #cfe0ff;
  background: linear-gradient(135deg, #f3f8ff, #dfeeff);
}

.alarm-stats__card--total {
  border-color: #ffd3d6;
  background: linear-gradient(135deg, #fff5f5, #ffe4e6);
}

.alarm-stats__card--processing {
  border-color: #ffe1b3;
  background: linear-gradient(135deg, #fffaf0, #ffefd0);
}

.alarm-stats__text {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.alarm-stats__value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.alarm-stats__value--primary,
.alarm-stats__value--handled {
  color: var(--td-color-primary);
}

.alarm-stats__value--danger,
.alarm-stats__value--total {
  color: var(--td-color-danger);
}

.alarm-stats__value--warning,
.alarm-stats__value--processing {
  color: var(--td-color-warning);
}

.alarm-stats__label {
  font-size: 13px;
  color: var(--td-color-text-secondary);
  white-space: nowrap;
}

.alarm-stats__icon {
  font-size: 46px;
  color: currentColor;
  opacity: 0.22;
}

@media (max-width: 1280px) {
  .alarm-stats {
    grid-template-columns: 1fr 1fr;
  }

  .alarm-stats__today {
    grid-column: span 2;
  }
}
</style>
