<template>
  <section class="settlement-settle settlement-page">
    <header class="settlement-settle__head no-print">
      <h1 class="settlement-settle__title">对账结算</h1>
    </header>

    <div class="settlement-settle__toolbar no-print">
      <div class="settlement-settle__filters">
        <el-date-picker
          v-model="month"
          type="month"
          value-format="YYYY-MM"
          placeholder="选择结算月份"
          :clearable="false"
          class="settlement-settle__month"
          @change="handleMonthChange"
        />
        <el-button type="primary" :loading="generating" @click="handleGenerate">
          生成单据
        </el-button>
        <div v-if="settlementDocument" class="settlement-settle__meta">
          <el-tag :type="settlementDocument.status === 'SENT' ? 'success' : 'info'" size="small">
            {{ settlementDocument.statusLabel }}
          </el-tag>
          <span>生成时间：{{ settlementDocument.generatedTime }}</span>
          <span v-if="settlementDocument.emailSentTime">发送时间：{{ settlementDocument.emailSentTime }}</span>
        </div>
      </div>
      <div class="settlement-settle__actions">
        <el-button
          v-if="canSend"
          type="primary"
          plain
          :loading="sending"
          :disabled="!settlementDocument || loading || generating"
          @click="handleSend"
        >
          发送邮件
        </el-button>
        <el-button
          v-if="canPrint"
          :icon="Printer"
          :disabled="!settlementDocument || loading"
          @click="handlePrint"
        >
          打印
        </el-button>
      </div>
    </div>

    <p class="settlement-settle__hint no-print">
      正式单据按自然月生成并固化数据快照；同月重复生成返回同一张单据，金额与明细不会被后续改数覆盖。
    </p>

    <div v-loading="loading" class="settlement-settle__body settlement-page__body">
      <SettlementSheet v-if="settlementDocument" :data="settlementDocument.sheet" />
      <el-empty
        v-else-if="!loading"
        :description="errorText || '该月尚未生成正式结算单'"
        class="settlement-settle__empty"
      />
    </div>

    <section class="settlement-settle__history no-print">
      <div class="settlement-settle__history-head">
        <h2 class="settlement-settle__history-title">历史单据</h2>
        <span class="settlement-settle__history-hint">按月倒序，可查看明细并再次打印</span>
      </div>
      <el-table
        v-loading="historyLoading"
        :data="historyRecords"
        empty-text="暂无正式结算单"
        class="settlement-settle__table"
      >
        <el-table-column prop="periodMonth" label="月份" align="center" width="100" />
        <el-table-column prop="settlementNo" label="单据编号" align="center" width="150" />
        <el-table-column label="项目总收益（元）" align="right" width="150">
          <template #default="{ row }">{{ formatSettlementAmount(row.totalIncome) }}</template>
        </el-table-column>
        <el-table-column label="立民分享（元）" align="right" width="130">
          <template #default="{ row }">{{ formatSettlementAmount(row.ownerShare) }}</template>
        </el-table-column>
        <el-table-column label="绿执行分享（元）" align="right" width="140">
          <template #default="{ row }">{{ formatSettlementAmount(row.investorShare) }}</template>
        </el-table-column>
        <el-table-column label="状态" align="center" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SENT' ? 'success' : 'info'" size="small">
              {{ row.statusLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="generatedTime" label="生成时间" align="center" width="170" />
        <el-table-column prop="emailSentTime" label="邮件发送时间" align="center" width="170">
          <template #default="{ row }">{{ row.emailSentTime || '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <TablePagination
        v-model:page-num="historyQuery.pageNum"
        v-model:page-size="historyQuery.pageSize"
        :page-sizes="[5, 10, 20]"
        :total="historyTotal"
        @change="loadHistory"
      />
    </section>
  </section>
</template>

<script setup lang="ts">
/**
 * 对账结算页：按月生成正式结算单、发送邮件、打印与历史回查。
 * 单据版面直接读取后端生成时固化的快照；同月重复生成由后端幂等返回同一张。
 */
import { computed, onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { Printer } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SettlementSheet from './components/SettlementSheet.vue'
import TablePagination from '@/components/table/TablePagination.vue'
import {
  generateSettlement,
  getSettlementDetail,
  getSettlementList,
  sendSettlementEmail
} from '@/api/settlement'
import { usePagedQuery } from '@/composables/usePagedQuery'
import { useUserStore } from '@/stores/user'
import type {
  SettlementDocument,
  SettlementListQuery,
  SettlementListItem,
  SettlementSendResult
} from '@/types/settlement'
import { formatSettlementAmount } from '@/utils/settlement'

const userStore = useUserStore()
const canSend = computed(() => userStore.hasPermission('settlement:send'))
const canPrint = computed(() => userStore.hasPermission('settlement:print'))

const month = ref(dayjs().format('YYYY-MM'))
const settlementDocument = ref<SettlementDocument | null>(null)
const loading = ref(false)
const generating = ref(false)
const sending = ref(false)
const errorText = ref('')

const historyQuery = reactive<SettlementListQuery>({
  month: undefined,
  pageNum: 1,
  pageSize: 5
})
const {
  records: historyRecords,
  total: historyTotal,
  loading: historyLoading,
  load: loadHistory
} = usePagedQuery(historyQuery, getSettlementList)

onMounted(async () => {
  await loadHistory()
  const latest = historyRecords.value[0]
  if (latest) {
    month.value = latest.periodMonth
    await openDocument(latest.id)
  } else {
    await loadMonth(month.value)
  }
})

async function loadMonth(targetMonth: string): Promise<void> {
  loading.value = true
  errorText.value = ''
  try {
    const page = await getSettlementList({ month: targetMonth, pageNum: 1, pageSize: 1 })
    const first = page.records[0]
    if (!first) {
      settlementDocument.value = null
      errorText.value = `${targetMonth} 尚未生成正式结算单，可点击“生成单据”`
      return
    }
    settlementDocument.value = await getSettlementDetail(first.id)
  } catch {
    settlementDocument.value = null
    errorText.value = '单据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

async function openDocument(id: number): Promise<void> {
  loading.value = true
  errorText.value = ''
  try {
    settlementDocument.value = await getSettlementDetail(id)
  } catch {
    settlementDocument.value = null
    errorText.value = '单据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function handleMonthChange(value: string | null): void {
  if (!value) {
    return
  }
  month.value = value
  void loadMonth(value)
}

async function handleGenerate(): Promise<void> {
  if (!month.value) {
    ElMessage.warning('请选择结算月份')
    return
  }
  generating.value = true
  try {
    settlementDocument.value = await generateSettlement(month.value)
    errorText.value = ''
    ElMessage.success('正式结算单已生成；同月重复提交会载入已有单据')
    await loadHistory()
  } catch {
    // 全局拦截器已提示后端拒绝原因（缺数据、缺电价或未来月份）
  } finally {
    generating.value = false
  }
}

async function handleSend(): Promise<void> {
  const current = settlementDocument.value
  if (!current) {
    return
  }
  try {
    await ElMessageBox.confirm(
      `将按系统配置的收件人推送单据 ${current.sheet.settlementNo}，是否继续？`,
      '发送结算单',
      { type: 'warning', confirmButtonText: '发送', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  sending.value = true
  try {
    const result = await sendSettlementEmail(current.id)
    // 发送成功后重新读取详情，以库内状态与发送时间为准，避免只改本地状态掩盖落库失败。
    if (result.success) {
      try {
        settlementDocument.value = await getSettlementDetail(current.id)
      } catch {
        // 详情刷新失败不改变发送结果，页面保留原单据并等待下次刷新
      }
    }
    showSendResult(result)
    await loadHistory()
  } catch {
    // 单据或快照缺失等前置错误由全局拦截器提示
  } finally {
    sending.value = false
  }
}

function showSendResult(result: SettlementSendResult): void {
  const lines = result.success
    ? [`已发送至 ${result.receiverCount} 位收件人：${result.receivers.join('、')}`]
    : [
        `发送失败：${result.failReason || '未知原因'}`,
        `收件人：${result.receivers.join('、') || '无'}`
      ]
  if (result.invalidReceivers.length > 0) {
    lines.push(`已跳过格式不合法的地址：${result.invalidReceivers.join('、')}`)
  }
  void ElMessageBox.alert(lines.join('；'), result.success ? '发送成功' : '发送失败', {
    type: result.success ? 'success' : 'error',
    confirmButtonText: '知道了'
  }).catch(() => undefined)
}

async function handleView(row: SettlementListItem): Promise<void> {
  month.value = row.periodMonth
  await openDocument(row.id)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function handlePrint(): void {
  if (!settlementDocument.value) {
    return
  }
  window.print()
}
</script>

<style scoped>
.settlement-settle {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.settlement-settle__title {
  font-size: 20px;
  font-weight: 600;
}

.settlement-settle__toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  background: #fff;
  border: 1px solid var(--td-color-border);
  border-radius: 4px;
}

.settlement-settle__filters {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.settlement-settle__month {
  width: 180px;
}

.settlement-settle__meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.settlement-settle__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.settlement-settle__hint {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.settlement-settle__body {
  min-height: 420px;
}

.settlement-settle__empty {
  padding: 72px 0;
  background: #fff;
  border: 1px solid var(--td-color-border);
  border-radius: 4px;
}

.settlement-settle__history {
  padding: 16px;
  background: #fff;
  border: 1px solid var(--td-color-border);
  border-radius: 4px;
}

.settlement-settle__history-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 12px;
}

.settlement-settle__history-title {
  font-size: 16px;
  font-weight: 600;
}

.settlement-settle__history-hint {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.settlement-settle__table {
  width: 100%;
}
</style>
