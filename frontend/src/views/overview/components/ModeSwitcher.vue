<template>
  <div class="mode-switcher-wrap">
    <div v-if="canSwitch" class="mode-switcher">
      <el-radio-group
        :model-value="runMode"
        size="small"
        :disabled="switching"
        aria-label="运行模式"
        @change="handleRunMode"
      >
        <el-radio-button v-for="item in RUN_MODE_OPTIONS" :key="item.value" :value="item.value">
          {{ item.label }}
        </el-radio-button>
      </el-radio-group>

      <el-radio-group
        :model-value="adjustMode"
        size="small"
        :disabled="switching || adjustDisabled"
        aria-label="调节模式"
        @change="handleAdjustMode"
      >
        <el-radio-button v-for="item in ADJUST_MODE_OPTIONS" :key="item.value" :value="item.value">
          {{ item.label }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <div v-else class="mode-switcher__readonly">
      <el-tag size="small" effect="plain" type="info">{{ RUN_MODE_LABELS[runMode] }}</el-tag>
      <el-tag size="small" effect="plain" type="info">{{ ADJUST_MODE_LABELS[adjustMode] }}</el-tag>
    </div>

    <span v-if="canSwitch && adjustDisabled" class="mode-switcher__hint">手动模式下调节模式不生效</span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  ADJUST_MODE_LABELS,
  ADJUST_MODE_OPTIONS,
  RUN_MODE_LABELS,
  RUN_MODE_OPTIONS
} from '@/config/mode'
import type { AdjustModeCode, RunModeCode } from '@/types/realtime'

const props = withDefaults(defineProps<{
  runMode: RunModeCode
  adjustMode: AdjustModeCode
  canSwitch: boolean
  switching?: boolean
}>(), {
  switching: false
})

const emit = defineEmits<{
  'switch-run-mode': [RunModeCode]
  'switch-adjust-mode': [AdjustModeCode]
}>()

const adjustDisabled = computed(() => props.runMode === 'MANUAL')

function handleRunMode(value: string | number | boolean | undefined): void {
  const target = value as RunModeCode
  if (target !== props.runMode) {
    emit('switch-run-mode', target)
  }
}

function handleAdjustMode(value: string | number | boolean | undefined): void {
  const target = value as AdjustModeCode
  if (target !== props.adjustMode) {
    emit('switch-adjust-mode', target)
  }
}
</script>

<style scoped>
.mode-switcher-wrap {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px 10px;
}

.mode-switcher {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.mode-switcher :deep(.el-radio-group) {
  flex-shrink: 0;
}

.mode-switcher :deep(.el-radio-button__inner) {
  padding: 5px 13px;
  border-color: var(--td-color-border);
  font-size: 12px;
  font-weight: 500;
  color: var(--td-color-text-secondary);
  box-shadow: none;
}

.mode-switcher :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  color: #fff;
  background: var(--td-color-primary);
  border-color: var(--td-color-primary);
  box-shadow: none;
}

.mode-switcher__readonly {
  display: flex;
  align-items: center;
  gap: 6px;
}

.mode-switcher__hint {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}
</style>
