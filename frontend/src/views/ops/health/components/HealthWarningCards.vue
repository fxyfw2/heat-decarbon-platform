<template>
  <section class="health-warning">
    <header class="health-warning__head">
      <span class="health-warning__dot" aria-hidden="true"></span>
      <h2 class="health-warning__title">低分设备预警</h2>
      <span class="health-warning__count">{{ records.length }}</span>
      <span class="health-warning__hint">低于阈值的设备置顶展示，可直接转为健康预警工单</span>
    </header>

    <div class="health-warning__grid">
      <article
        v-for="record in records"
        :key="record.deviceId"
        class="health-warning__card"
        :class="`health-warning__card--${record.band.toLowerCase()}`"
      >
        <div class="health-warning__card-head">
          <div class="health-warning__device">
            <h3 class="health-warning__name">{{ record.deviceName }}</h3>
            <span class="health-warning__meta">
              {{ record.typeName }}
              <template v-if="record.model"> · {{ record.model }}</template>
            </span>
          </div>
          <div class="health-warning__score" :style="{ color: bandColor(record.band) }">
            <strong>{{ formatHealthScore(record.healthScore) }}</strong>
            <span>分</span>
          </div>
        </div>

        <p class="health-warning__desc">
          {{ record.degradation || record.suggestion || '暂无劣化描述' }}
        </p>

        <footer class="health-warning__foot">
          <el-button link type="primary" @click="emit('detail', record)">
            查看详情 →
          </el-button>
          <el-tag
            v-if="record.openWorkOrderNo"
            type="warning"
            effect="plain"
            size="small"
          >
            已派单 {{ record.openWorkOrderNo }}
          </el-tag>
          <el-button
            v-else-if="canConvert"
            type="danger"
            plain
            size="small"
            @click="emit('convert', record)"
          >
            转工单
          </el-button>
        </footer>
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
/**
 * 低分设备预警卡：健康分低于阈值的设备横排置顶，展示劣化描述与评分；
 * 已存在未闭环健康预警工单时展示单号，否则提供一键转单入口。
 */
import { HEALTH_BAND_COLORS } from '@/config/health'
import { formatHealthScore } from '@/utils/health'
import type { HealthBandCode, HealthDeviceRecord } from '@/types/health'

defineProps<{
  records: HealthDeviceRecord[]
  canConvert: boolean
}>()

const emit = defineEmits<{
  detail: [record: HealthDeviceRecord]
  convert: [record: HealthDeviceRecord]
}>()

function bandColor(band: HealthBandCode): string {
  return HEALTH_BAND_COLORS[band] ?? '#f04438'
}
</script>

<style scoped>
.health-warning {
  margin: 16px 0 4px;
}

.health-warning__head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.health-warning__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--td-color-danger);
}

.health-warning__title {
  font-size: 15px;
  font-weight: 650;
  color: var(--td-color-text);
}

.health-warning__count {
  min-width: 22px;
  padding: 1px 8px;
  border-radius: 999px;
  background: #fee4e2;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
  color: var(--td-color-danger);
}

.health-warning__hint {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.health-warning__grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(420px, 1fr));
  gap: 14px;
}

.health-warning__card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 18px;
  border: 1px solid #ffd3d6;
  border-left: 4px solid var(--td-color-danger);
  border-radius: var(--td-radius-md);
  background: linear-gradient(135deg, #fffafa, #fff2f2);
}

.health-warning__card--yellow {
  border-color: #ffe2bd;
  border-left-color: var(--td-color-warning);
  background: linear-gradient(135deg, #fffdf8, #fff7ea);
}

.health-warning__card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.health-warning__device {
  min-width: 0;
}

.health-warning__name {
  overflow: hidden;
  font-size: 16px;
  font-weight: 650;
  color: var(--td-color-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.health-warning__meta {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.health-warning__score {
  display: flex;
  flex: none;
  align-items: baseline;
  gap: 2px;
}

.health-warning__score strong {
  font-size: 30px;
  font-weight: 700;
  line-height: 1;
}

.health-warning__score span {
  font-size: 13px;
}

.health-warning__desc {
  display: -webkit-box;
  overflow: hidden;
  font-size: 13px;
  line-height: 1.7;
  color: var(--td-color-text-secondary);
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.health-warning__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
}

@media (max-width: 900px) {
  .health-warning__grid {
    grid-template-columns: 1fr;
  }
}
</style>
