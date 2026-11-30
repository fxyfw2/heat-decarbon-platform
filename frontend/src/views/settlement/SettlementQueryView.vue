<template>
  <section class="settlement-query settlement-page">
    <header class="settlement-query__head no-print">
      <h1 class="settlement-query__title">对账查询</h1>
    </header>

    <div class="settlement-query__toolbar no-print">
      <div class="settlement-query__filters">
        <el-date-picker
          :model-value="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :clearable="false"
          class="settlement-query__date"
          @change="handleRangeChange"
        />
        <el-button type="primary" :icon="Search" :loading="loading" @click="handleSearch">
          生成单据
        </el-button>
        <el-button :icon="Refresh" :disabled="loading" @click="handleReset">重置</el-button>
      </div>
      <el-button
        v-if="canPrint"
        :icon="Printer"
        :disabled="!data || loading"
        @click="handlePrint"
      >
        打印
      </el-button>
    </div>

    <p class="settlement-query__hint no-print">
      试算单按所选区间实时计算，不产生正式结算记录；电费按日匹配当期电价档案。
    </p>

    <div v-loading="loading" class="settlement-query__body settlement-page__body">
      <SettlementSheet v-if="data" :data="data" draft />
      <el-empty
        v-else-if="!loading"
        :description="errorText || '暂无可试算的数据'"
        class="settlement-query__empty"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
/**
 * 对账查询页：按任意日期区间生成结算单预览并调用浏览器打印。
 * 首次进入不传日期，由后端取最新聚合日期往前 5 天，避免演示数据截止后默认区间为空。
 */
import { computed, onMounted, ref } from 'vue'
import { Printer, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import SettlementSheet from './components/SettlementSheet.vue'
import { getSettlementPreview } from '@/api/settlement'
import { useUserStore } from '@/stores/user'
import type { SettlementPreview } from '@/types/settlement'
import { validateSettlementRange } from '@/utils/settlement'

const userStore = useUserStore()
const canPrint = computed(() => userStore.hasPermission('settlement:print'))

const dateRange = ref<[string, string] | null>(null)
const data = ref<SettlementPreview | null>(null)
const loading = ref(false)
const errorText = ref('')

onMounted(() => {
  void load()
})

async function load(startDate?: string, endDate?: string): Promise<void> {
  loading.value = true
  errorText.value = ''
  try {
    const result = await getSettlementPreview(startDate, endDate)
    data.value = result
    dateRange.value = [result.periodStart, result.periodEnd]
  } catch {
    data.value = null
    errorText.value = '单据生成失败，请调整日期区间后重试'
  } finally {
    loading.value = false
  }
}

function handleRangeChange(value: unknown): void {
  dateRange.value = Array.isArray(value) && value.length === 2
    ? [String(value[0]), String(value[1])]
    : null
}

function handleSearch(): void {
  const message = validateSettlementRange(dateRange.value?.[0], dateRange.value?.[1])
  if (message) {
    ElMessage.warning(message)
    return
  }
  void load(dateRange.value?.[0], dateRange.value?.[1])
}

function handleReset(): void {
  dateRange.value = null
  void load()
}

function handlePrint(): void {
  if (!data.value) {
    return
  }
  window.print()
}
</script>

<style scoped>
.settlement-query {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.settlement-query__title {
  font-size: 20px;
  font-weight: 600;
}

.settlement-query__toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #fff;
  border: 1px solid var(--td-color-border);
  border-radius: 4px;
}

.settlement-query__filters {
  display: flex;
  align-items: center;
  gap: 12px;
}

.settlement-query__date {
  width: 280px;
}

.settlement-query__hint {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.settlement-query__body {
  min-height: 420px;
}

.settlement-query__empty {
  padding: 72px 0;
  background: #fff;
  border: 1px solid var(--td-color-border);
  border-radius: 4px;
}
</style>
