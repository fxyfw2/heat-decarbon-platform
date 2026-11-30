<template>
  <section class="indicator-tile" :class="`indicator-tile--${tone}`">
    <span class="indicator-tile__accent" aria-hidden="true"></span>
    <span class="indicator-tile__icon">
      <el-icon><component :is="icon" /></el-icon>
    </span>
    <div class="indicator-tile__content">
      <span class="indicator-tile__label">{{ label }}</span>
      <div class="indicator-tile__value-row">
        <slot name="prefix"></slot>
        <strong class="indicator-tile__value">{{ value }}</strong>
        <span v-if="unit" class="indicator-tile__unit">{{ unit }}</span>
      </div>
      <div v-if="$slots.extra" class="indicator-tile__extra">
        <slot name="extra"></slot>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { Component } from 'vue'

type IndicatorTone = 'primary' | 'success' | 'warning' | 'info'

withDefaults(defineProps<{
  label: string
  value: string
  unit?: string
  tone?: IndicatorTone
  icon: Component
}>(), {
  unit: '',
  tone: 'primary'
})
</script>

<style scoped>
.indicator-tile {
  position: relative;
  display: flex;
  gap: 12px;
  min-width: 0;
  min-height: 104px;
  padding: 15px 18px 14px 20px;
  overflow: hidden;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.indicator-tile__accent {
  position: absolute;
  top: 16px;
  bottom: 16px;
  left: 0;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: var(--tile-color);
}

.indicator-tile--primary {
  --tile-color: #2f6bff;
  --tile-bg: #eaf0ff;
}

.indicator-tile--success {
  --tile-color: #17b26a;
  --tile-bg: #e9f9f1;
}

.indicator-tile--warning {
  --tile-color: #f79009;
  --tile-bg: #fef4e6;
}

.indicator-tile--info {
  --tile-color: #0e9384;
  --tile-bg: #e6f6f4;
}

.indicator-tile__icon {
  display: grid;
  flex-shrink: 0;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: var(--tile-bg);
  color: var(--tile-color);
  font-size: 21px;
}

.indicator-tile__content {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.indicator-tile__label {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.indicator-tile__value-row {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 6px;
  min-width: 0;
}

.indicator-tile__value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -0.01em;
  color: var(--td-color-text);
}

.indicator-tile__unit {
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.indicator-tile__extra {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 2px;
}
</style>
