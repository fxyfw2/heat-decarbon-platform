<template>
  <ErrorPanel code="403" title="无访问权限" :description="description">
    <el-button type="primary" @click="router.replace('/overview')">返回运行总览</el-button>
    <el-button :loading="loggingOut" @click="logout">切换账号</el-button>
  </ErrorPanel>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ErrorPanel from '@/components/feedback/ErrorPanel.vue'
import { useLogout } from '@/composables/useLogout'

const route = useRoute()
const router = useRouter()
const { loggingOut, logout } = useLogout()

const description = computed(() => {
  const from = typeof route.query.from === 'string' ? route.query.from : ''
  return from
    ? `当前账号无权访问 ${from}，如需访问请联系管理员调整角色权限。`
    : '当前账号无权访问该页面，如需访问请联系管理员调整角色权限。'
})
</script>
