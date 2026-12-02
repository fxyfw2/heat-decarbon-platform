<template>
  <div class="workorder-stats">
    <div class="workorder-stats__card workorder-stats__card--total">
      <div class="workorder-stats__body">
        <span class="workorder-stats__value workorder-stats__value--primary">{{ stats.monthTotal }}</span>
        <span class="workorder-stats__label">本月工单数</span>
        <span class="workorder-stats__hint">统计月 {{ stats.statMonth || '--' }}</span>
      </div>
      <el-icon class="workorder-stats__icon"><Tickets /></el-icon>
    </div>

    <div class="workorder-stats__card workorder-stats__card--rate">
      <div class="workorder-stats__body">
        <span class="workorder-stats__value workorder-stats__value--success">
          {{ stats.closedRate }}<small class="workorder-stats__unit">%</small>
        </span>
        <span class="workorder-stats__label">本月闭环率</span>
        <el-progress
          :percentage="stats.closedRate"
          :show-text="false"
          :stroke-width="6"
          color="#1fbf75"
          class="workorder-stats__progress"
        />
      </div>
      <el-icon class="workorder-stats__icon"><CircleCheckFilled /></el-icon>
    </div>

    <div class="workorder-stats__card workorder-stats__card--cost">
      <div class="workorder-stats__body">
        <span class="workorder-stats__value workorder-stats__value--primary">
          {{ stats.avgCostHours === null ? '—' : stats.avgCostHours
          }}<small v-if="stats.avgCostHours !== null" class="workorder-stats__unit">h</small>
        </span>
        <span class="workorder-stats__label">平均处理时长</span>
      </div>
      <el-icon class="workorder-stats__icon"><Clock /></el-icon>
    </div>

    <div class="workorder-stats__card workorder-stats__card--overdue">
      <div class="workorder-stats__body">
        <span class="workorder-stats__value workorder-stats__value--danger">{{ stats.overdueCount }}</span>
        <span class="workorder-stats__label">超时工单数</span>
      </div>
      <el-icon class="workorder-stats__icon"><AlarmClock /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 维保工单四项统计卡：本月工单数、闭环率、平均处理时长与未闭环超时数。
 * 统计月由后端锚定，当前月无工单时回退到最新工单所在月。
 */
import { AlarmClock, CircleCheckFilled, Clock, Tickets } from '@element-plus/icons-vue'
import type { WorkOrderStats } from '@/types/workorder'

defineProps<{
  stats: WorkOrderStats
}>()
</script>

<style scoped>
.workorder-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin: 18px 0 8px;
}

.workorder-stats__card {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 104px;
  padding: 18px 22px;
  overflow: hidden;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
}

.workorder-stats__card--total {
  border-color: #cfe0ff;
  background: linear-gradient(135deg, #f5f9ff, #e4f0ff);
}

.workorder-stats__card--rate {
  border-color: #c9efdd;
  background: linear-gradient(135deg, #f4fdf8, #ddf7e9);
}

.workorder-stats__card--cost {
  border-color: #d7e3ff;
  background: linear-gradient(135deg, #f6f9ff, #e9f1ff);
}

.workorder-stats__card--overdue {
  border-color: #ffd3d6;
  background: linear-gradient(135deg, #fff6f6, #ffe5e7);
}

.workorder-stats__body {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.workorder-stats__value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.1;
}

.workorder-stats__unit {
  margin-left: 2px;
  font-size: 14px;
  font-weight: 500;
}

.workorder-stats__value--primary {
  color: var(--td-color-primary);
}

.workorder-stats__value--success {
  color: #1fbf75;
}

.workorder-stats__value--danger {
  color: var(--td-color-danger);
}

.workorder-stats__label {
  font-size: 13px;
  color: var(--td-color-text-secondary);
  white-space: nowrap;
}

.workorder-stats__hint {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.workorder-stats__progress {
  width: 190px;
  max-width: 100%;
  margin-top: 2px;
}

.workorder-stats__icon {
  flex: none;
  margin-left: 10px;
  font-size: 46px;
  color: currentColor;
  opacity: 0.18;
}

@media (max-width: 1280px) {
  .workorder-stats {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
