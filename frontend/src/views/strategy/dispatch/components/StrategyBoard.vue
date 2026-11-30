<template>
  <section class="strategy-board">
    <header class="strategy-board__head">
      <div>
        <h2 class="strategy-board__title">调度策略</h2>
        <p class="strategy-board__subtitle">
          优化策略（{{ strategyCount }} 条）· 策略日期 {{ data?.date ?? '—' }}
        </p>
      </div>
      <el-button
        v-if="canIssue"
        type="primary"
        size="small"
        :loading="issuingAll"
        :disabled="pendingCount === 0 || issuingId !== null"
        @click="emit('issue-all')"
      >
        一键全部下发
      </el-button>
    </header>

    <div v-if="failed" class="strategy-board__alert">
      <span>调度策略加载失败，请检查后端服务或稍后重试。</span>
      <el-button link type="primary" :loading="loading" @click="emit('retry')">重试</el-button>
    </div>

    <div v-loading="loading" class="strategy-board__body">
      <el-empty
        v-if="!loading && !failed && strategyCount === 0"
        :description="emptyText"
        :image-size="72"
      />

      <div v-else-if="!failed" class="strategy-board__grid">
        <article
          v-for="item in strategies"
          :key="item.id"
          class="strategy-card"
          :style="{ borderLeftColor: STRATEGY_TYPE_COLORS[item.strategyType] }"
        >
          <header class="strategy-card__head">
            <span class="strategy-card__period">{{ item.periodLabel }}</span>
            <el-tag size="small" effect="light" :type="STRATEGY_STATUS_TONES[item.status]">
              {{ item.statusLabel }}
            </el-tag>
          </header>

          <h3 class="strategy-card__name">{{ item.strategyName }}</h3>

          <div class="strategy-card__devices">
            <el-tag
              v-for="tag in item.deviceTags"
              :key="tag"
              size="small"
              effect="plain"
              type="info"
            >
              {{ tag }}
            </el-tag>
          </div>

          <footer class="strategy-card__foot">
            <span class="strategy-card__benefit">+{{ formatInteger(item.expectedBenefit) }} 元</span>
            <el-button
              v-if="canIssue && item.status === 'PENDING'"
              size="small"
              plain
              type="primary"
              :loading="issuingId === item.id"
              :disabled="issuingAll"
              @click="emit('issue', item.id)"
            >
              确认下发
            </el-button>
          </footer>

          <p v-if="item.latestIssue" class="strategy-card__issue">
            {{ item.latestIssue.issueByName }} · {{ item.latestIssue.issueTime }} ·
            {{ item.latestIssue.resultLabel }}
          </p>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  STRATEGY_STATUS_TONES,
  STRATEGY_TYPE_COLORS
} from '@/config/dispatch'
import type { DispatchStrategyList } from '@/types/dispatch'
import { formatInteger } from '@/utils/dispatch'

const props = defineProps<{
  data: DispatchStrategyList | null
  loading: boolean
  failed: boolean
  canIssue: boolean
  issuingId: number | null
  issuingAll: boolean
}>()

const emit = defineEmits<{
  issue: [number]
  'issue-all': []
  retry: []
}>()

const strategies = computed(() => props.data?.strategies ?? [])
const strategyCount = computed(() => props.data?.total ?? strategies.value.length)
const pendingCount = computed(() => props.data?.pendingCount ?? 0)
const emptyText = computed(() => (props.data && !props.data.hasForecast
  ? '当日暂无负荷预测，无法生成调度策略'
  : '当日暂无调度策略'))
</script>

<style scoped>
.strategy-board {
  display: flex;
  flex-direction: column;
  min-height: 320px;
  padding: 14px 16px 16px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.strategy-board__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.strategy-board__title {
  font-size: 14px;
  font-weight: 650;
  color: var(--td-color-text);
}

.strategy-board__subtitle {
  margin-top: 2px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.strategy-board__alert {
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

.strategy-board__body {
  flex: 1;
  margin-top: 12px;
}

.strategy-board__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.strategy-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 14px;
  border: 1px solid var(--td-color-border-light);
  border-left: 3px solid transparent;
  border-radius: var(--td-radius-sm);
  background: #fcfcfd;
}

.strategy-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.strategy-card__period {
  font-size: 13px;
  font-weight: 650;
  color: var(--td-color-text);
}

.strategy-card__name {
  font-size: 13px;
  font-weight: 600;
  color: #2f6bff;
}

.strategy-card__devices {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 22px;
}

.strategy-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
}

.strategy-card__benefit {
  font-size: 14px;
  font-weight: 650;
  color: #17b26a;
}

.strategy-card__issue {
  font-size: 11px;
  line-height: 1.5;
  color: var(--td-color-text-tertiary);
}

@media (max-width: 1200px) {
  .strategy-board__grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
