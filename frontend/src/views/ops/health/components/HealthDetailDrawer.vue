<template>
  <el-drawer
    v-model="visible"
    title="设备健康详情"
    size="560px"
    :destroy-on-close="true"
    @closed="handleClosed"
  >
    <div v-loading="loading" class="health-detail">
      <template v-if="detail">
        <header class="health-detail__head">
          <div class="health-detail__title">
            <h2>{{ detail.deviceName }}</h2>
            <p>
              {{ detail.typeName }}
              <template v-if="detail.model"> · {{ detail.model }}</template>
              · {{ detail.deviceCode }}
            </p>
          </div>
          <div class="health-detail__score" :style="{ color: bandColor }">
            <strong>{{ formatHealthScore(detail.healthScore) }}</strong>
            <span>分</span>
            <el-tag :type="bandTagType(detail.band)" effect="dark" size="small">
              {{ detail.bandLabel }}
            </el-tag>
          </div>
        </header>

        <el-alert
          :title="detail.degradation || '暂无劣化描述'"
          :type="alertType"
          :closable="false"
          show-icon
          class="health-detail__alert"
        />
        <p class="health-detail__suggestion">{{ detail.suggestion || '暂无运维建议' }}</p>

        <el-descriptions :column="2" border size="small" class="health-detail__desc">
          <el-descriptions-item label="安装日期">{{ detail.installDate || '--' }}</el-descriptions-item>
          <el-descriptions-item label="评估日期">{{ detail.assessDate }}</el-descriptions-item>
          <el-descriptions-item label="运行状态">{{ runStatusLabel(detail.runStatus) }}</el-descriptions-item>
          <el-descriptions-item label="运行时长">{{ formatRunningHours(detail.runningHours) }} h</el-descriptions-item>
          <el-descriptions-item label="启停次数">{{ detail.startStopCount ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="剩余寿命">{{ formatLifeYears(detail.remainingLifeYears) }} 年</el-descriptions-item>
          <el-descriptions-item label="效率（当前/额定）">
            {{ formatEfficiency(detail.efficiencyCurrent, detail.efficiencyRated, detail.efficiencyUnit) }}
            {{ detail.efficiencyUnit === 'COP' ? 'COP' : '%' }}
          </el-descriptions-item>
          <el-descriptions-item label="振动">{{ vibrationText }}</el-descriptions-item>
          <el-descriptions-item label="电流负载">{{ currentText }}</el-descriptions-item>
        </el-descriptions>

        <section class="health-detail__section">
          <h3>评分构成</h3>
          <div v-if="breakdownItems.length" class="health-detail__breakdown">
            <div v-for="item in breakdownItems" :key="item.key" class="breakdown-item">
              <div class="breakdown-item__head">
                <span>{{ item.label }}</span>
                <span class="breakdown-item__weight">权重 {{ item.weight }}%</span>
                <strong :style="{ color: componentScoreColor(item.score) }">
                  {{ formatHealthScore(item.score) }}
                </strong>
              </div>
              <el-progress
                :percentage="clampPercent(item.score)"
                :show-text="false"
                :stroke-width="6"
                :color="componentScoreColor(item.score)"
              />
            </div>
          </div>
          <el-empty v-else description="暂无评分构成" :image-size="60" />
        </section>

        <section class="health-detail__section">
          <h3>健康趋势</h3>
          <HealthTrendChart
            v-if="detail.history.length"
            :points="detail.history"
            :threshold="detail.lowScoreThreshold"
          />
          <el-empty v-else description="暂无历史评估" :image-size="60" />
        </section>

        <section class="health-detail__section">
          <h3>评分规则</h3>
          <div class="health-detail__rule">
            <p>
              {{ detail.rule.ruleName }}
              <el-tag v-if="detail.rule.fallback" size="small" type="info" effect="plain">
                默认规则
              </el-tag>
            </p>
            <p class="health-detail__rule-meta">
              权重 {{ detail.rule.runtimeWeight }} / {{ detail.rule.startStopWeight }} /
              {{ detail.rule.efficiencyWeight }} / {{ detail.rule.vibrationWeight }}；
              低分阈值 {{ detail.rule.lowScoreThreshold }}；寿命基准 {{ detail.rule.remainingLifeBaseYears }} 年
            </p>
          </div>
        </section>

        <footer class="health-detail__foot">
          <el-tag v-if="detail.openWorkOrderNo" type="warning" effect="plain">
            已派单 {{ detail.openWorkOrderNo }}
          </el-tag>
          <el-button
            v-else-if="canConvert && detail.lowScoreWarning"
            type="danger"
            @click="emit('convert', detail)"
          >
            转健康预警工单
          </el-button>
        </footer>
      </template>
      <el-empty
        v-else-if="!loading"
        :description="loadFailed ? '健康详情加载失败，请重试' : '暂无健康评估记录'"
      />
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
/**
 * 设备健康详情抽屉：展示评分、特征、评分构成、最近 12 次趋势与生效规则；
 * 低分且未派单的设备可直接转健康预警工单。
 */
import { computed, ref, watch } from 'vue'
import { getHealthDetail } from '@/api/health'
import { HEALTH_BAND_COLORS } from '@/config/health'
import {
  bandTagType,
  componentScoreColor,
  formatEfficiency,
  formatHealthScore,
  formatLifeYears,
  formatRunningHours
} from '@/utils/health'
import HealthTrendChart from '@/views/ops/health/components/HealthTrendChart.vue'
import type { HealthDetail, HealthDeviceRecord } from '@/types/health'

const props = defineProps<{
  modelValue: boolean
  deviceId: number | null
  canConvert: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  convert: [record: HealthDeviceRecord]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const detail = ref<HealthDetail | null>(null)
const loading = ref(false)
const loadFailed = ref(false)
let requestSeq = 0

watch(
  [() => props.modelValue, () => props.deviceId],
  ([open, deviceId]) => {
    if (open && deviceId) {
      void load(deviceId)
    }
  }
)

const bandColor = computed(() => {
  const band = detail.value?.band
  return band ? HEALTH_BAND_COLORS[band] : '#f04438'
})

const alertType = computed<'success' | 'warning' | 'error'>(() => {
  switch (detail.value?.band) {
    case 'GREEN':
      return 'success'
    case 'YELLOW':
      return 'warning'
    default:
      return 'error'
  }
})

const breakdownItems = computed(() => {
  const breakdown = detail.value?.breakdown
  if (!breakdown) {
    return []
  }
  return [
    {
      key: 'runtime',
      label: '运行时长',
      score: breakdown.runtimeScore,
      weight: breakdown.runtimeWeight
    },
    {
      key: 'startStop',
      label: '启停次数',
      score: breakdown.startStopScore,
      weight: breakdown.startStopWeight
    },
    {
      key: 'efficiency',
      label: '效率劣化',
      score: breakdown.efficiencyScore,
      weight: breakdown.efficiencyWeight
    },
    {
      key: 'vibration',
      label: '振动电流',
      score: breakdown.vibrationScore,
      weight: breakdown.vibrationWeight
    }
  ]
})

const vibrationText = computed(() => {
  const value = detail.value?.vibration
  return value === null || value === undefined ? '—' : `${Number(value).toFixed(2)} mm/s`
})

const currentText = computed(() => {
  const value = detail.value?.currentValue
  return value === null || value === undefined ? '—' : `${Number(value).toFixed(2)}%`
})

async function load(deviceId: number): Promise<void> {
  const seq = ++requestSeq
  loading.value = true
  loadFailed.value = false
  try {
    const result = await getHealthDetail(deviceId)
    if (seq === requestSeq) {
      detail.value = result
    }
  } catch {
    if (seq === requestSeq) {
      detail.value = null
      loadFailed.value = true
    }
  } finally {
    if (seq === requestSeq) {
      loading.value = false
    }
  }
}

function handleClosed(): void {
  requestSeq++
  detail.value = null
  loadFailed.value = false
  loading.value = false
}

function clampPercent(value: number): number {
  return Math.min(100, Math.max(0, Number(value)))
}

function runStatusLabel(status: string): string {
  switch (status) {
    case 'RUNNING':
      return '运行'
    case 'STOPPED':
      return '停机'
    case 'MAINTENANCE':
      return '检修'
    default:
      return status || '--'
  }
}
</script>

<style scoped>
.health-detail {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 320px;
}

.health-detail__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.health-detail__title {
  min-width: 0;
}

.health-detail__title h2 {
  font-size: 20px;
  font-weight: 700;
  color: var(--td-color-text);
}

.health-detail__title p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.health-detail__score {
  display: flex;
  flex: none;
  align-items: baseline;
  gap: 3px;
}

.health-detail__score strong {
  font-size: 34px;
  font-weight: 700;
  line-height: 1;
}

.health-detail__score span {
  margin-right: 8px;
  font-size: 13px;
}

.health-detail__suggestion {
  font-size: 13px;
  line-height: 1.8;
  color: var(--td-color-text-secondary);
}

.health-detail__section h3 {
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 650;
  color: var(--td-color-text);
}

.health-detail__breakdown {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 14px 16px;
  border: 1px solid var(--td-color-border-light);
  border-radius: var(--td-radius-sm);
  background: #fafbfc;
}

.breakdown-item__head {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 5px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.breakdown-item__weight {
  color: var(--td-color-text-tertiary);
}

.breakdown-item__head strong {
  margin-left: auto;
  font-size: 13px;
  font-weight: 650;
}

.health-detail__rule {
  padding: 12px 14px;
  border: 1px solid var(--td-color-border-light);
  border-radius: var(--td-radius-sm);
  background: #fafbfc;
  font-size: 13px;
  color: var(--td-color-text-secondary);
}

.health-detail__rule-meta {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--td-color-text-tertiary);
}

.health-detail__foot {
  display: flex;
  justify-content: flex-end;
  padding-top: 4px;
}
</style>
