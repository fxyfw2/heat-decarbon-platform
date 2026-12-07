<template>
  <div class="health-stats">
    <div class="health-stats__card health-stats__card--average">
      <div class="health-stats__body">
        <span class="health-stats__value health-stats__value--primary">
          {{ formatHealthScore(stats.averageScore) }}
        </span>
        <span class="health-stats__label">平均健康分</span>
        <span class="health-stats__hint">评估日 {{ stats.statDate || '--' }}</span>
      </div>
      <el-icon class="health-stats__icon"><Odometer /></el-icon>
    </div>

    <div class="health-stats__card health-stats__card--low">
      <div class="health-stats__body">
        <span class="health-stats__value health-stats__value--danger">{{ stats.lowScoreCount }}</span>
        <span class="health-stats__label">低分设备</span>
        <span class="health-stats__hint">健康分 &lt; {{ stats.lowScoreThreshold }}</span>
      </div>
      <el-icon class="health-stats__icon"><WarningFilled /></el-icon>
    </div>

    <div class="health-stats__card health-stats__card--maintenance">
      <div class="health-stats__body">
        <span class="health-stats__value health-stats__value--warning">{{ stats.maintenanceCount }}</span>
        <span class="health-stats__label">待维护设备</span>
        <span class="health-stats__hint">健康分 &lt; {{ HEALTH_MAINTENANCE_THRESHOLD }}</span>
      </div>
      <el-icon class="health-stats__icon"><Tools /></el-icon>
    </div>

    <div class="health-stats__card health-stats__card--total">
      <div class="health-stats__body">
        <span class="health-stats__value health-stats__value--info">{{ stats.deviceTotal }}</span>
        <span class="health-stats__label">评估设备数</span>
        <span class="health-stats__hint">
          绿 {{ stats.greenCount }} · 黄 {{ stats.yellowCount }} · 红 {{ stats.redCount }}
        </span>
      </div>
      <el-icon class="health-stats__icon"><Files /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 设备健康四项统计卡：平均健康分、低分设备数、待维护设备数与评估设备数。
 * 数值由后端按当前类型筛选计算，与列表共用同一批最新评估行。
 */
import { Files, Odometer, Tools, WarningFilled } from '@element-plus/icons-vue'
import { HEALTH_MAINTENANCE_THRESHOLD } from '@/config/health'
import { formatHealthScore } from '@/utils/health'
import type { HealthSummary } from '@/types/health'

defineProps<{
  stats: HealthSummary
}>()
</script>

<style scoped>
.health-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin: 18px 0 8px;
}

.health-stats__card {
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

.health-stats__card--average {
  border-color: #cfe0ff;
  background: linear-gradient(135deg, #f5f9ff, #e4f0ff);
}

.health-stats__card--low {
  border-color: #ffd3d6;
  background: linear-gradient(135deg, #fff6f6, #ffe5e7);
}

.health-stats__card--maintenance {
  border-color: #ffe2bd;
  background: linear-gradient(135deg, #fffaf2, #fdf0dc);
}

.health-stats__card--total {
  border-color: #c9ece6;
  background: linear-gradient(135deg, #f5fdfb, #e3f7f3);
}

.health-stats__body {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.health-stats__value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.1;
}

.health-stats__value--primary {
  color: var(--td-color-primary);
}

.health-stats__value--danger {
  color: var(--td-color-danger);
}

.health-stats__value--warning {
  color: var(--td-color-warning);
}

.health-stats__value--info {
  color: #0e9384;
}

.health-stats__label {
  font-size: 13px;
  color: var(--td-color-text-secondary);
  white-space: nowrap;
}

.health-stats__hint {
  overflow: hidden;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.health-stats__icon {
  flex: none;
  margin-left: 10px;
  font-size: 46px;
  color: currentColor;
  opacity: 0.18;
}

@media (max-width: 1280px) {
  .health-stats {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
