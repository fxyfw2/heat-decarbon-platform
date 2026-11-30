<template>
  <el-dialog
    v-model="visible"
    :title="title"
    :width="width"
    :close-on-click-modal="false"
    :close-on-press-escape="!loading"
    :show-close="!loading"
    @closed="emit('closed')"
  >
    <slot />
    <template #footer>
      <el-button :disabled="loading" @click="handleCancel">取消</el-button>
      <el-button type="primary" :loading="loading" @click="emit('confirm')">{{ confirmText }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed } from 'vue'

/**
 * 表单弹窗外壳：统一标题、底部按钮、提交中状态与关闭策略。
 * 业务表单通过默认插槽传入，提交动作由父组件在 confirm 事件中执行。
 */
const props = withDefaults(defineProps<{
  modelValue: boolean
  title: string
  width?: string
  loading?: boolean
  confirmText?: string
}>(), {
  width: '600px',
  loading: false,
  confirmText: '确定'
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: []
  cancel: []
  closed: []
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

function handleCancel(): void {
  emit('cancel')
  visible.value = false
}
</script>
