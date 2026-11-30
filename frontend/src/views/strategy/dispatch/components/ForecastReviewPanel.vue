<template>
  <section class="review-panel">
    <header class="review-panel__head">
      <div>
        <h2 class="review-panel__title">T+1 回看</h2>
        <p class="review-panel__subtitle">回看日 {{ reviewDateText }}</p>
      </div>
      <span v-if="generatedAt" class="review-panel__generated">生成 {{ generatedAt }}</span>
    </header>

    <div v-if="failed" class="review-panel__alert">
      <span>回看数据加载失败，请检查后端服务或稍后重试。</span>
      <el-button link type="primary" :loading="loading" @click="emit('retry')">重试</el-button>
    </div>

    <div v-loading="loading" class="review-panel__body">
      <el-empty
        v-if="!loading && !failed && !hasData"
        description="昨日预测或实测数据不完整，暂无法回看"
        :image-size="72"
      />

      <dl v-else-if="hasData" class="review-panel__rows">
        <div class="review-row">
          <dt>昨日预测热量</dt>
          <dd>{{ predictedText }}<span class="review-row__unit">GJ</span></dd>
        </div>
        <div class="review-row">
          <dt>昨日实际热量</dt>
          <dd>{{ actualText }}<span class="review-row__unit">GJ</span></dd>
        </div>
        <div class="review-row">
          <dt>回看偏差</dt>
          <dd class="review-deviation">
            <span class="review-deviation__value">{{ deviationText }}</span>
            <el-tag v-if="conclusionLabel" size="small" :type="conclusionTone">
              {{ conclusionLabel }}
            </el-tag>
          </dd>
        </div>
      </dl>
    </div>

    <footer v-if="!failed && hasData" class="review-panel__foot">
      可信阈值 {{ thresholdText }}% · 绝对偏差不超过阈值判定模型可信
    </footer>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { REVIEW_CONCLUSION_TONES, type TagTone } from '@/config/dispatch'
import type { ForecastReview } from '@/types/dispatch'
import { formatNumber } from '@/utils/dispatch'

const props = defineProps<{
  data: ForecastReview | null
  loading: boolean
  failed: boolean
}>()

const emit = defineEmits<{
  retry: []
}>()

const hasData = computed(() => props.data?.hasData === true)
const reviewDateText = computed(() => props.data?.reviewDate ?? '—')
const generatedAt = computed(() => props.data?.generatedAt ?? '')
const predictedText = computed(() => formatNumber(props.data?.predictedHeatGj ?? null, 1))
const actualText = computed(() => formatNumber(props.data?.actualHeatGj ?? null, 1))
const thresholdText = computed(() => formatNumber(props.data?.thresholdPercent ?? null, 2))
const conclusionLabel = computed(() => props.data?.conclusionLabel ?? '')
const conclusion = computed(() => props.data?.conclusion ?? null)
const conclusionTone = computed<TagTone>(() => (conclusion.value
  ? REVIEW_CONCLUSION_TONES[conclusion.value]
  : 'info'))

const deviationText = computed(() => {
  const value = props.data?.deviationPercent
  if (value === null || value === undefined) {
    return '—'
  }
  return `${value > 0 ? '+' : ''}${formatNumber(value, 2)}%`
})
</script>

<style scoped>
.review-panel {
  display: flex;
  flex-direction: column;
  min-height: 320px;
  padding: 14px 16px 12px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.review-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.review-panel__title {
  font-size: 14px;
  font-weight: 650;
  color: var(--td-color-text);
}

.review-panel__subtitle {
  margin-top: 2px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.review-panel__generated {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}

.review-panel__alert {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 10px;
  padding: 8px 12px;
  border: 1px solid #fecdca;
  border-radius: var(--td-radius-sm);
  background: #fef3f2;
  font-size: 12px;
  color: #b42318;
}

.review-panel__body {
  flex: 1;
}

.review-panel__rows {
  display: flex;
  flex-direction: column;
  gap: 26px;
  margin: 26px 0 18px;
}

.review-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 18px;
  border-bottom: 1px dashed var(--td-color-border-light);
}

.review-row:last-child {
  padding-bottom: 0;
  border-bottom: none;
}

.review-row dt {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.review-row dd {
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-size: 20px;
  font-weight: 650;
  color: var(--td-color-text);
}

.review-row__unit {
  font-size: 12px;
  font-weight: 500;
  color: var(--td-color-text-tertiary);
}

.review-deviation {
  align-items: center;
}

.review-deviation__value {
  font-size: 18px;
  font-weight: 650;
  color: #17b26a;
}

.review-panel__foot {
  padding-top: 10px;
  border-top: 1px solid var(--td-color-border-light);
  font-size: 11px;
  line-height: 1.6;
  color: var(--td-color-text-tertiary);
}
</style>
