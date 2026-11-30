<template>
  <article class="settlement-sheet">
    <header class="settlement-sheet__head">
      <p class="settlement-sheet__project">{{ data.projectName }}</p>
      <h2 class="settlement-sheet__title">
        {{ data.sheetTitle }}
        <span v-if="draft" class="settlement-sheet__badge">试算</span>
      </h2>
    </header>

    <div class="settlement-sheet__meta">
      <span>单据编号：{{ data.settlementNo }}</span>
      <span>结算周期：{{ data.periodLabel }}</span>
    </div>

    <table class="settlement-sheet__summary">
      <tbody>
        <tr>
          <th>项目总收益</th>
          <th>【立民】分享</th>
          <th>【绿执行】分享</th>
          <th>总节约标煤</th>
          <th>总减排量</th>
        </tr>
        <tr>
          <td>{{ formatSettlementAmount(data.summary.totalIncome) }} 元</td>
          <td>{{ formatSettlementAmount(data.summary.ownerShare) }} 元</td>
          <td>{{ formatSettlementAmount(data.summary.investorShare) }} 元</td>
          <td>{{ formatSettlementIndicator(data.summary.totalSavingTce) }} tce</td>
          <td>{{ formatSettlementIndicator(data.summary.totalReductionTco2) }} t</td>
        </tr>
      </tbody>
    </table>

    <table class="settlement-sheet__table">
      <caption>热泵系统节费计算（{{ data.heatPump.areaScope }} 区）</caption>
      <thead>
        <tr>
          <th class="col-value">供应热量</th>
          <th class="col-tier">时段</th>
          <th>热泵用电量</th>
          <th>水泵用电量</th>
          <th>电费</th>
          <th class="col-formula">收益（系统说明）</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(row, index) in data.heatPump.rows" :key="row.tier">
          <td v-if="index === 0" :rowspan="data.heatPump.rows.length" class="cell-value">
            <strong>{{ formatSettlementQuantity(data.heatPump.heatSupplyGj) }}</strong>
            <span> GJ</span>
          </td>
          <td>{{ row.tierLabel }}</td>
          <td>{{ formatSettlementQuantity(row.heatPumpEnergy) }} kWh</td>
          <td>{{ formatSettlementQuantity(row.pumpEnergy) }} kWh</td>
          <td>{{ formatSettlementAmount(row.fee) }} 元</td>
          <td
            v-if="index === 0"
            :rowspan="data.heatPump.rows.length"
            class="cell-formula"
          >
            <span>{{ data.heatPump.formulaDesc }}</span>
            <strong
              class="cell-formula__value"
              :class="{ 'is-negative': isNegativeAmount(data.heatPump.savingIncome) }"
            >
              {{ formatSettlementAmount(data.heatPump.savingIncome) }} 元
            </strong>
          </td>
        </tr>
      </tbody>
    </table>

    <table class="settlement-sheet__table">
      <caption>电锅炉系统节费计算（{{ data.boiler.areaScope }} 区）</caption>
      <thead>
        <tr>
          <th class="col-value">锅炉蒸汽产量</th>
          <th class="col-tier">时段</th>
          <th>用电量</th>
          <th>电费</th>
          <th class="col-note">系数说明</th>
          <th class="col-formula">收益</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(row, index) in data.boiler.rows" :key="row.tier">
          <td v-if="index === 0" :rowspan="data.boiler.rows.length" class="cell-value">
            <strong>{{ formatSettlementQuantity(data.boiler.steamOutputT) }}</strong>
            <span> t</span>
          </td>
          <td>{{ row.tierLabel }}</td>
          <td>{{ formatSettlementQuantity(row.energy) }} kWh</td>
          <td>{{ formatSettlementAmount(row.fee) }} 元</td>
          <td v-if="index === 0" :rowspan="data.boiler.rows.length" class="cell-note">
            {{ data.boiler.coefficientDesc }}
          </td>
          <td v-if="index === 0" :rowspan="data.boiler.rows.length" class="cell-formula">
            <span>{{ data.boiler.formulaDesc }}</span>
            <strong
              class="cell-formula__value"
              :class="{ 'is-negative': isNegativeAmount(data.boiler.savingIncome) }"
            >
              {{ formatSettlementAmount(data.boiler.savingIncome) }} 元
            </strong>
          </td>
        </tr>
      </tbody>
    </table>

    <table class="settlement-sheet__table">
      <caption>管网系统节费计算（{{ data.pipe.areaScope }} 区）</caption>
      <thead>
        <tr>
          <th>生产蒸汽量</th>
          <th>使用蒸汽量</th>
          <th>改造前的管网损耗比例</th>
          <th>改造后的管网损耗比例</th>
          <th class="col-note">系数说明</th>
          <th class="col-formula">收益</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>{{ formatSettlementQuantity(data.pipe.producedSteamT) }} t</td>
          <td>{{ formatSettlementQuantity(data.pipe.usedSteamT) }} t</td>
          <td>{{ formatSettlementPercent(data.pipe.lossBefore) }}</td>
          <td>{{ formatSettlementPercent(data.pipe.lossAfter) }}</td>
          <td class="cell-note">
            改造前的蒸汽单价 {{ formatSettlementAmount(data.pipe.steamPrice) }} 元/t；节约汽量
            {{ formatSettlementQuantity(data.pipe.savedSteamT) }} t
          </td>
          <td class="cell-formula">
            <span>{{ data.pipe.formulaDesc }}</span>
            <strong
              class="cell-formula__value"
              :class="{ 'is-negative': isNegativeAmount(data.pipe.savingIncome) }"
            >
              {{ formatSettlementAmount(data.pipe.savingIncome) }} 元
            </strong>
          </td>
        </tr>
      </tbody>
    </table>

    <footer class="settlement-sheet__notes">
      <p class="settlement-sheet__notes-title">备注说明：</p>
      <p>1. 本页电价及说明</p>
      <div class="settlement-sheet__price-list">
        <p v-for="day in data.priceNotes" :key="day.date">
          [{{ formatSettlementDate(day.date) }}] 尖时：{{ formatSettlementPrice(day.sharpPrice) }} 元，
          峰时：{{ formatSettlementPrice(day.peakPrice) }} 元，
          平时：{{ formatSettlementPrice(day.flatPrice) }} 元，
          谷时：{{ formatSettlementPrice(day.valleyPrice) }} 元，
          深谷时：{{ formatSettlementPrice(day.deepValleyPrice) }} 元
        </p>
      </div>
      <p>2. 电费按日匹配生效日期不晚于当日的电价版本；结算周期内任一天缺少生效电价或日计量数据时整单拒绝。</p>
      <p v-if="draft">3. 本单据为对账试算，不产生正式结算记录；正式单据在对账结算页按月生成。</p>
    </footer>
  </article>
</template>

<script setup lang="ts">
/**
 * 结算单版面：抬头、收益汇总、三张系统计算表与逐日电价备注。
 * 对账查询与后续对账结算共用本组件；`draft` 为 true 时在标题旁标注“试算”。
 */
import type { SettlementPreview } from '@/types/settlement'
import {
  formatSettlementAmount,
  formatSettlementDate,
  formatSettlementIndicator,
  formatSettlementPercent,
  formatSettlementPrice,
  formatSettlementQuantity,
  isNegativeAmount
} from '@/utils/settlement'

defineProps<{
  data: SettlementPreview
  draft?: boolean
}>()
</script>

<style scoped>
.settlement-sheet {
  width: 100%;
  max-width: 1120px;
  margin: 0 auto;
  padding: 28px 36px 24px;
  color: var(--td-color-text);
  background: #fff;
  border: 1px solid var(--td-color-border);
  border-radius: 4px;
  box-shadow: 0 1px 4px rgb(16 24 40 / 6%);
}

.settlement-sheet__head {
  text-align: center;
}

.settlement-sheet__project {
  font-size: 13px;
  color: var(--td-color-text-secondary);
}

.settlement-sheet__title {
  margin-top: 8px;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 4px;
}

.settlement-sheet__badge {
  display: inline-block;
  margin-left: 8px;
  padding: 0 6px;
  font-size: 12px;
  font-weight: 400;
  line-height: 20px;
  letter-spacing: 0;
  color: #b54708;
  vertical-align: middle;
  background: #fffaeb;
  border: 1px solid #fedf89;
  border-radius: 2px;
}

.settlement-sheet__meta {
  display: flex;
  justify-content: space-between;
  margin: 16px 0 8px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.settlement-sheet table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.settlement-sheet th,
.settlement-sheet td {
  padding: 7px 8px;
  font-size: 12px;
  line-height: 1.7;
  text-align: center;
  word-break: break-word;
  border: 1px solid #d0d5dd;
}

.settlement-sheet th {
  font-weight: 600;
  color: var(--td-color-text-secondary);
  background: #f9fafb;
}

.settlement-sheet__summary {
  margin-bottom: 14px;
}

.settlement-sheet__summary th {
  font-weight: 400;
  background: #f7f8fa;
}

.settlement-sheet__summary td {
  font-size: 15px;
  font-weight: 600;
}

.settlement-sheet__table {
  margin-bottom: 14px;
}

.settlement-sheet__table caption {
  padding: 7px 8px;
  font-size: 12px;
  font-weight: 600;
  color: var(--td-color-text-secondary);
  caption-side: top;
  background: #f7f8fa;
  border: 1px solid #d0d5dd;
  border-bottom: none;
}

.col-value {
  width: 15%;
}

.col-tier {
  width: 10%;
}

.col-note {
  width: 20%;
}

.col-formula {
  width: 27%;
}

.cell-value {
  font-size: 14px;
  background: #fcfcfd;
}

.cell-note {
  font-size: 11px;
  line-height: 1.8;
  text-align: left;
}

.cell-formula {
  font-size: 11px;
  line-height: 1.8;
  text-align: left;
  vertical-align: middle;
}

.cell-formula__value {
  display: block;
  margin-top: 6px;
  font-size: 13px;
  color: var(--td-color-text);
}

.settlement-sheet .is-negative {
  color: #d92d20;
}

.settlement-sheet__notes {
  margin-top: 16px;
  padding: 10px 14px;
  font-size: 11px;
  line-height: 1.9;
  color: var(--td-color-text-secondary);
  border: 1px dashed #d0d5dd;
}

.settlement-sheet__notes-title {
  font-weight: 600;
  color: var(--td-color-text);
}

.settlement-sheet__price-list {
  max-height: 220px;
  overflow-y: auto;
}

@media print {
  .settlement-sheet {
    max-width: none;
    padding: 0;
    border: none;
    border-radius: 0;
    box-shadow: none;
  }

  .settlement-sheet__price-list {
    max-height: none;
    overflow: visible;
  }
}
</style>
