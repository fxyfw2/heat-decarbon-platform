<template>
  <section class="page">
    <header class="page__head">
      <h1 class="page__title">{{ title }}</h1>
      <el-tag size="small" effect="plain" type="info">页面骨架</el-tag>
    </header>

    <div class="page__body">
      <el-icon class="page__icon"><Grid /></el-icon>
      <p class="page__hint">导航、权限与实时通道已接入，业务内容将在后续交付中实现。</p>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Grid } from '@element-plus/icons-vue'

const route = useRoute()

const title = computed(() => route.meta.title || '页面')
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.page__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.page__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.page__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 16px;
  padding: 40px 24px;
  border: 1px dashed var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: #fcfcfd;
  text-align: center;
}

.page__icon {
  font-size: 34px;
  color: var(--td-color-text-tertiary);
}

.page__hint {
  font-size: 14px;
  color: var(--td-color-text-secondary);
}
</style>
