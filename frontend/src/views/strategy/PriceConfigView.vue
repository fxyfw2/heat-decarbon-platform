<template>
  <section class="price-config">
    <header class="price-config__head">
      <h1 class="price-config__title">电价配置</h1>
    </header>

    <div class="price-config__filter">
      <el-date-picker
        v-model="query.month"
        type="month"
        value-format="YYYY-MM"
        placeholder="选择月份"
        :clearable="false"
        class="price-config__month"
      />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
      <div class="price-config__spacer"></div>
      <el-button v-if="canEdit" type="primary" @click="openCreate">新增</el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="records"
      empty-text="暂无电价方案"
      class="price-config__table"
    >
      <el-table-column prop="effectiveDate" label="生效日期" align="center" width="130" />
      <el-table-column label="尖时电价（元/kWh）" align="center">
        <template #default="{ row }">{{ formatPrice(row.sharpPrice) }}</template>
      </el-table-column>
      <el-table-column label="峰时电价（元/kWh）" align="center">
        <template #default="{ row }">{{ formatPrice(row.peakPrice) }}</template>
      </el-table-column>
      <el-table-column label="平时电价（元/kWh）" align="center">
        <template #default="{ row }">{{ formatPrice(row.flatPrice) }}</template>
      </el-table-column>
      <el-table-column label="谷时电价（元/kWh）" align="center">
        <template #default="{ row }">{{ formatPrice(row.valleyPrice) }}</template>
      </el-table-column>
      <el-table-column label="深谷时电价（元/kWh）" align="center">
        <template #default="{ row }">{{ formatPrice(row.deepValleyPrice) }}</template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" align="center" width="190" />
      <el-table-column v-if="canEdit" label="操作" align="center" width="130">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <TablePagination
      v-model:page-num="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      @change="load"
    />

    <FormDialog
      v-model="dialogVisible"
      :title="dialogTitle"
      :loading="saving"
      @confirm="handleSubmit"
      @closed="handleDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="170px">
        <el-form-item label="所属月份" prop="priceMonth">
          <el-date-picker
            v-model="form.priceMonth"
            type="month"
            value-format="YYYY-MM"
            placeholder="选择月份"
            :clearable="false"
            :disabled="editingId !== null"
            class="price-config__form-control"
            @change="handleFormMonthChange"
          />
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker
            v-model="form.effectiveDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择生效日期"
            :clearable="false"
            :disabled="editingId !== null"
            class="price-config__form-control"
          />
        </el-form-item>
        <el-form-item label="尖时电价（元/kWh）" prop="sharpPrice">
          <el-input-number
            v-model="form.sharpPrice"
            :step="0.01"
            :precision="4"
            controls-position="right"
            class="price-config__form-control"
          />
        </el-form-item>
        <el-form-item label="峰时电价（元/kWh）" prop="peakPrice">
          <el-input-number
            v-model="form.peakPrice"
            :step="0.01"
            :precision="4"
            controls-position="right"
            class="price-config__form-control"
          />
        </el-form-item>
        <el-form-item label="平时电价（元/kWh）" prop="flatPrice">
          <el-input-number
            v-model="form.flatPrice"
            :step="0.01"
            :precision="4"
            controls-position="right"
            class="price-config__form-control"
          />
        </el-form-item>
        <el-form-item label="谷时电价（元/kWh）" prop="valleyPrice">
          <el-input-number
            v-model="form.valleyPrice"
            :step="0.01"
            :precision="4"
            controls-position="right"
            class="price-config__form-control"
          />
        </el-form-item>
        <el-form-item label="深谷时电价（元/kWh）" prop="deepValleyPrice">
          <el-input-number
            v-model="form.deepValleyPrice"
            :step="0.01"
            :precision="4"
            controls-position="right"
            class="price-config__form-control"
          />
        </el-form-item>
      </el-form>
    </FormDialog>
  </section>
</template>

<script setup lang="ts">
/**
 * 电价配置页：查询页范式的首个落地页。
 * 结构固定为“筛选栏 → 查询/重置 → 新增 → 表格 → 分页 → 表单弹窗”，
 * 取数编排复用 usePagedQuery，页脚复用 TablePagination，弹窗复用 FormDialog。
 */
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import FormDialog from '@/components/dialog/FormDialog.vue'
import TablePagination from '@/components/table/TablePagination.vue'
import {
  createElectricityPrice,
  deleteElectricityPrice,
  getElectricityPricePage,
  updateElectricityPrice
} from '@/api/electricityPrice'
import { usePagedQuery } from '@/composables/usePagedQuery'
import { useUserStore } from '@/stores/user'
import type { ElectricityPrice, ElectricityPriceForm, ElectricityPricePayload } from '@/types/electricityPrice'

const PRICE_MIN = 0
const PRICE_MAX = 10

const userStore = useUserStore()
const canEdit = computed(() => userStore.hasPermission('strategy:price:edit'))

const query = reactive({
  month: dayjs().format('YYYY-MM'),
  pageNum: 1,
  pageSize: 10
})

const { records, total, loading, load, search } = usePagedQuery(query, (params) =>
  getElectricityPricePage({
    month: params.month,
    pageNum: params.pageNum,
    pageSize: params.pageSize
  })
)

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<ElectricityPriceForm>(createEmptyForm())

const dialogTitle = computed(() => (editingId.value === null ? '新增电价方案' : '编辑电价方案'))

const rules: FormRules = {
  priceMonth: [{ required: true, message: '请选择所属月份', trigger: 'change' }],
  effectiveDate: [{ required: true, message: '请选择生效日期', trigger: 'change' }],
  sharpPrice: [
    { required: true, message: '请输入尖时电价', trigger: 'change' },
    { type: 'number', min: PRICE_MIN, max: PRICE_MAX, message: '尖时电价应在 0 ~ 10 元/kWh 之间', trigger: 'change' }
  ],
  peakPrice: [
    { required: true, message: '请输入峰时电价', trigger: 'change' },
    { type: 'number', min: PRICE_MIN, max: PRICE_MAX, message: '峰时电价应在 0 ~ 10 元/kWh 之间', trigger: 'change' }
  ],
  flatPrice: [
    { required: true, message: '请输入平时电价', trigger: 'change' },
    { type: 'number', min: PRICE_MIN, max: PRICE_MAX, message: '平时电价应在 0 ~ 10 元/kWh 之间', trigger: 'change' }
  ],
  valleyPrice: [
    { required: true, message: '请输入谷时电价', trigger: 'change' },
    { type: 'number', min: PRICE_MIN, max: PRICE_MAX, message: '谷时电价应在 0 ~ 10 元/kWh 之间', trigger: 'change' }
  ],
  deepValleyPrice: [
    { required: true, message: '请输入深谷时电价', trigger: 'change' },
    { type: 'number', min: PRICE_MIN, max: PRICE_MAX, message: '深谷时电价应在 0 ~ 10 元/kWh 之间', trigger: 'change' }
  ]
}

function createEmptyForm(): ElectricityPriceForm {
  const month = dayjs().format('YYYY-MM')
  return {
    priceMonth: month,
    effectiveDate: `${month}-01`,
    sharpPrice: undefined,
    peakPrice: undefined,
    flatPrice: undefined,
    valleyPrice: undefined,
    deepValleyPrice: undefined
  }
}

function formatPrice(value: number | null | undefined): string {
  if (value === null || value === undefined) {
    return '--'
  }
  return Number(value).toFixed(4)
}

function handleSearch(): void {
  void search()
}

function handleReset(): void {
  query.month = dayjs().format('YYYY-MM')
  query.pageSize = 10
  void search()
}

function openCreate(): void {
  editingId.value = null
  Object.assign(form, createEmptyForm())
  form.priceMonth = query.month
  form.effectiveDate = `${query.month}-01`
  dialogVisible.value = true
  void nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row: ElectricityPrice): void {
  editingId.value = row.id
  form.priceMonth = row.priceMonth
  form.effectiveDate = row.effectiveDate
  form.sharpPrice = row.sharpPrice
  form.peakPrice = row.peakPrice
  form.flatPrice = row.flatPrice
  form.valleyPrice = row.valleyPrice
  form.deepValleyPrice = row.deepValleyPrice
  dialogVisible.value = true
  void nextTick(() => formRef.value?.clearValidate())
}

function handleFormMonthChange(month: string | null): void {
  if (editingId.value !== null || !month) {
    return
  }
  form.effectiveDate = `${month}-01`
}

async function handleSubmit(): Promise<void> {
  const formEl = formRef.value
  if (!formEl) {
    return
  }
  const valid = await formEl.validate().catch(() => false)
  if (!valid) {
    return
  }

  const { priceMonth, effectiveDate, sharpPrice, peakPrice, flatPrice, valleyPrice, deepValleyPrice } = form
  if (!effectiveDate || sharpPrice === undefined || peakPrice === undefined || flatPrice === undefined
    || valleyPrice === undefined || deepValleyPrice === undefined) {
    ElMessage.warning('请完整填写生效日期与五段电价')
    return
  }

  const payload: ElectricityPricePayload = {
    priceMonth,
    effectiveDate,
    sharpPrice,
    peakPrice,
    flatPrice,
    valleyPrice,
    deepValleyPrice
  }

  saving.value = true
  try {
    if (editingId.value === null) {
      await createElectricityPrice(payload)
      ElMessage.success('电价方案已新增')
      query.month = priceMonth
      query.pageNum = 1
    } else {
      await updateElectricityPrice(editingId.value, payload)
      ElMessage.success('电价方案已更新')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 请求拦截器已给出错误提示，保留弹窗供用户修正
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: ElectricityPrice): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `确认删除 ${row.effectiveDate} 生效的电价方案？删除后该版本不可恢复。`,
      '删除电价方案',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    await deleteElectricityPrice(row.id)
    ElMessage.success('电价方案已删除')
    await load()
  } catch {
    // 被结算或调度引用时由服务端拒绝，错误提示已由拦截器展示
  }
}

function handleDialogClosed(): void {
  formRef.value?.clearValidate()
}

onMounted(() => {
  void load()
})
</script>

<style scoped>
.price-config {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.price-config__head {
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.price-config__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.price-config__filter {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 18px 0 16px;
}

.price-config__month {
  width: 200px;
}

.price-config__spacer {
  flex: 1;
}

.price-config__table {
  width: 100%;
}

.price-config__form-control {
  width: 100%;
}
</style>
