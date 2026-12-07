<template>
  <div class="health-score-bar">
    <div class="health-score-bar__track">
      <span
        class="health-score-bar__fill"
        :style="{ width: `${percent}%`, background: color }"
      />
    </div>
    <span class="health-score-bar__value" :style="{ color }">{{ scoreText }}</span>
  </div>
</template>

<script setup lang="ts">
/**
 * 健康分彩色进度条：绿 ≥85、黄 70-85、红 <70，数值跟随条形右侧展示。
 */
import { computed } from 'vue'
import { HEALTH_BAND_COLORS } from '@/config/health'
import { formatHealthScore } from '@/utils/health'
import type { HealthBandCode } from '@/types/health'

const props = defineProps<{
  score: number
  band: HealthBandCode
}>()

const percent = computed(() => Math.min(Math.max(Number(props.score), 0), 100))

const color = computed(() => HEALTH_BAND_COLORS[props.band] ?? '#98a2b3')

const scoreText = computed(() => formatHealthScore(props.score))
</script>

<style scoped>
.health-score-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.health-score-bar__track {
  flex: 1;
  height: 8px;
  overflow: hidden;
  border-radius: 999px;
  background: #eef2f7;
}

.health-score-bar__fill {
  display: block;
  height: 100%;
  border-radius: inherit;
  transition: width 0.3s ease;
}

.health-score-bar__value {
  flex: none;
  min-width: 34px;
  font-size: 13px;
  font-weight: 650;
  text-align: right;
}
</style>
