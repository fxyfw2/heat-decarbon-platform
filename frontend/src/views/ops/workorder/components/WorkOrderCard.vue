<template>
  <article
    class="workorder-card"
    :class="[
      `workorder-card--${record.status.toLowerCase()}`,
      {
        'workorder-card--high': record.priority === 'HIGH',
        'workorder-card--overdue': record.overdue
      }
    ]"
    role="button"
    tabindex="0"
    :aria-label="`查看工单 ${record.orderNo} 详情`"
    @click="emit('select')"
    @keydown.enter.prevent="emit('select')"
    @keydown.space.prevent="emit('select')"
  >
    <header class="workorder-card__head">
      <span class="workorder-card__no">{{ record.orderNo }}</span>
      <span class="workorder-card__tags">
        <el-tag
          v-if="record.priority === 'HIGH'"
          size="small"
          type="danger"
          effect="dark"
        >
          {{ record.priorityLabel }}
        </el-tag>
        <el-tag
          v-else-if="record.priority === 'LOW'"
          size="small"
          type="info"
          effect="plain"
        >
          {{ record.priorityLabel }}
        </el-tag>
        <el-tag size="small" :type="sourceTagType" effect="light">{{ record.sourceLabel }}</el-tag>
      </span>
    </header>

    <h3 class="workorder-card__title" :title="record.title">{{ record.title }}</h3>
    <p class="workorder-card__device">{{ record.deviceName }}</p>
    <p class="workorder-card__desc" :title="record.description || ''">
      {{ record.description || '暂无描述' }}
    </p>

    <div class="workorder-card__meta">
      <span>负责人：{{ record.assignee || '--' }}</span>
      <span v-if="record.costHours !== null" class="workorder-card__cost">{{ record.costHours }}h</span>
    </div>

    <footer class="workorder-card__foot">
      <span>{{ record.createTime }}</span>
      <el-tag v-if="record.overdue" size="small" type="danger" effect="plain">超时</el-tag>
    </footer>
  </article>
</template>

<script setup lang="ts">
/**
 * 看板工单卡片：编号、来源、优先级、标题、设备、描述、负责人、耗时与创建时间。
 * 未闭环且超时的工单使用红色描边与“超时”标签提示；点击或回车打开详情抽屉。
 */
import { computed } from 'vue'
import type { WorkOrderRecord } from '@/types/workorder'

const props = defineProps<{
  record: WorkOrderRecord
}>()

const emit = defineEmits<{
  select: []
}>()

const sourceTagType = computed<'' | 'primary' | 'success' | 'warning' | 'danger' | 'info'>(() => {
  switch (props.record.source) {
    case 'HEALTH_WARNING':
      return 'warning'
    case 'ALARM_CONVERT':
      return 'danger'
    default:
      return 'primary'
  }
})
</script>

<style scoped>
.workorder-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 14px 16px;
  border: 1px solid var(--td-color-border);
  border-left: 3px solid var(--td-color-primary);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  cursor: pointer;
  transition: box-shadow 0.2s ease, transform 0.2s ease;
}

.workorder-card:focus-visible {
  outline: 2px solid var(--td-color-primary);
  outline-offset: 2px;
}

.workorder-card:hover {
  box-shadow: 0 6px 18px rgb(31 79 214 / 10%);
  transform: translateY(-1px);
}

.workorder-card--pending {
  border-left-color: #8a94a6;
}

.workorder-card--processing {
  border-left-color: var(--td-color-warning);
}

.workorder-card--pending_acceptance {
  border-left-color: var(--td-color-primary);
}

.workorder-card--closed {
  border-left-color: #1fbf75;
}

.workorder-card--high {
  border-color: #f3c26b;
  border-left-color: #f0a020;
  background: #fffdf6;
}

.workorder-card--overdue {
  border-color: var(--td-color-danger);
  border-left-color: var(--td-color-danger);
  background: #fffafa;
}

.workorder-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.workorder-card__no {
  font-size: 12px;
  font-weight: 600;
  color: var(--td-color-text-secondary);
  letter-spacing: 0.02em;
}

.workorder-card__tags {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.workorder-card__title {
  margin: 0;
  overflow: hidden;
  font-size: 15px;
  font-weight: 650;
  line-height: 1.4;
  color: var(--td-color-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.workorder-card__device {
  margin: 0;
  font-size: 13px;
  font-weight: 500;
  color: var(--td-color-primary);
}

.workorder-card__desc {
  display: -webkit-box;
  margin: 0;
  overflow: hidden;
  font-size: 13px;
  line-height: 1.6;
  color: var(--td-color-text-secondary);
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.workorder-card__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.workorder-card__cost {
  font-weight: 600;
  color: var(--td-color-text);
}

.workorder-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding-top: 8px;
  border-top: 1px dashed var(--td-color-border-light);
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}
</style>
