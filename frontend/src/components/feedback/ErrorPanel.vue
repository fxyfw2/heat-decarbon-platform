<template>
  <section class="error-panel">
    <span class="error-panel__code">{{ code }}</span>
    <h1 class="error-panel__title">{{ title }}</h1>
    <p class="error-panel__desc">{{ description }}</p>
    <div class="error-panel__actions">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  code: string
  title: string
  description: string
}>()
</script>

<style scoped>
.error-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 108px);
  padding: 48px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
  text-align: center;
}

.error-panel__code {
  font-size: 72px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: 0.04em;
  color: var(--td-color-primary-light);
  -webkit-text-stroke: 1px var(--td-color-primary);
}

.error-panel__title {
  margin-top: 18px;
  font-size: 22px;
  font-weight: 650;
  color: var(--td-color-text);
}

.error-panel__desc {
  max-width: 520px;
  margin-top: 10px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--td-color-text-secondary);
}

.error-panel__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 28px;
}
</style>
