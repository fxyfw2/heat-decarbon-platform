<template>
  <div class="app-brand" :class="[`app-brand--${theme}`, { 'app-brand--compact': compact }]">
    <span class="app-brand__mark" aria-hidden="true">
      <svg viewBox="0 0 48 48" fill="none">
        <path
          d="M24 3.5 42.5 14v20L24 44.5 5.5 34V14L24 3.5Z"
          stroke="currentColor"
          stroke-width="2"
          stroke-linejoin="round"
        />
        <path
          d="M24 13.5c4.6 5.4 7.4 8.9 7.4 12.6a7.4 7.4 0 1 1-14.8 0c0-3.7 2.8-7.2 7.4-12.6Z"
          fill="currentColor"
        />
        <path
          d="M24 21.5c1.9 2.4 3 4 3 5.6a3 3 0 1 1-6 0c0-1.6 1.1-3.2 3-5.6Z"
          class="app-brand__flame"
        />
      </svg>
    </span>
    <span class="app-brand__text">
      <strong>工业热力脱碳</strong>
      <span>数智化控制软件</span>
    </span>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    theme?: 'light' | 'dark'
    compact?: boolean
  }>(),
  {
    theme: 'light',
    compact: false
  }
)
</script>

<style scoped>
.app-brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: var(--td-color-text);
}

.app-brand__mark {
  display: inline-flex;
  width: 40px;
  height: 40px;
  flex: none;
  color: var(--td-color-primary);
}

.app-brand__mark svg {
  width: 100%;
  height: 100%;
}

.app-brand__flame {
  fill: var(--td-color-bg-card);
}

.app-brand__text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  line-height: 1.2;
}

.app-brand__text strong {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.app-brand__text span {
  font-size: 11px;
  letter-spacing: 0.22em;
  color: var(--td-color-text-tertiary);
}

.app-brand--dark {
  color: #ffffff;
}

.app-brand--dark .app-brand__mark {
  color: #7ea2ff;
}

.app-brand--dark .app-brand__flame {
  fill: var(--td-color-bg-dark);
}

.app-brand--dark .app-brand__text span {
  color: rgba(255, 255, 255, 0.55);
}

.app-brand--compact {
  gap: 9px;
}

.app-brand--compact .app-brand__mark {
  width: 32px;
  height: 32px;
}

.app-brand--compact .app-brand__text strong {
  font-size: 15px;
}

.app-brand--compact .app-brand__text span {
  font-size: 10px;
}
</style>
