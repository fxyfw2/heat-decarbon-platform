<template>
  <ErrorPanel code="404" title="页面不存在" description="访问的页面不存在或已被移除，请检查地址是否正确。">
    <el-button type="primary" @click="router.replace('/overview')">返回运行总览</el-button>
    <el-button @click="router.back()">返回上一页</el-button>
  </ErrorPanel>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import ErrorPanel from '@/components/feedback/ErrorPanel.vue'

const router = useRouter()
</script>
