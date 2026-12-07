<template>
  <nav class="app-nav" aria-label="主导航">
    <template v-for="group in visibleGroups" :key="group.key">
      <el-dropdown
        v-if="group.children?.length"
        trigger="click"
        placement="bottom-start"
        @command="navigate"
      >
        <button
          type="button"
          class="app-nav__item"
          :class="{ 'app-nav__item--active': isActive(group) }"
          :aria-current="isActive(group) ? 'page' : undefined"
        >
          <el-icon class="app-nav__icon"><component :is="group.icon" /></el-icon>
          <span>{{ group.title }}</span>
          <el-icon class="app-nav__chevron"><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item
              v-for="child in group.children"
              :key="child.path"
              :command="child.path"
              :class="{ 'app-nav__dropdown-item--active': route.path === child.path }"
            >
              {{ child.title }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <button
        v-else
        type="button"
        class="app-nav__item"
        :class="{ 'app-nav__item--active': isActive(group) }"
        :aria-current="isActive(group) ? 'page' : undefined"
        @click="navigate(group.path)"
      >
        <el-icon class="app-nav__icon"><component :is="group.icon" /></el-icon>
        <span>{{ group.title }}</span>
      </button>
    </template>
  </nav>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { MODULE_META, PAGE_ROUTES, type ModuleMeta } from '@/router/pages'
import { useUserStore } from '@/stores/user'

interface NavLeaf {
  title: string
  path: string
}

interface NavGroup extends ModuleMeta {
  path: string
  children?: NavLeaf[]
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

/**
 * 导航由路由定义派生：模块元数据来自 MODULE_META，页面清单来自 PAGE_ROUTES。
 * 当前账号无任何可访问子页的模块整组隐藏；单页模块直接跳转，多页模块展开下拉。
 */
const visibleGroups = computed<NavGroup[]>(() => [...MODULE_META]
  .sort((left, right) => left.order - right.order)
  .map((module): NavGroup | null => {
    const modulePages = PAGE_ROUTES.filter((page) => page.meta?.module === module.key)
    const permittedPages: NavLeaf[] = modulePages
      .filter((page) => userStore.hasPermission(String(page.meta?.permission ?? '')))
      .sort((left, right) => Number(left.meta?.navOrder ?? 0) - Number(right.meta?.navOrder ?? 0))
      .map((page) => ({
        title: String(page.meta?.title ?? ''),
        path: `/${page.path}`
      }))

    if (permittedPages.length === 0) {
      return null
    }

    const singlePageModule = modulePages.length === 1
    return {
      ...module,
      path: singlePageModule ? permittedPages[0].path : `/${module.key}`,
      children: singlePageModule ? undefined : permittedPages
    }
  })
  .filter((group): group is NavGroup => group !== null))

function isActive(group: NavGroup): boolean {
  if (route.path === group.path) {
    return true
  }
  return group.children?.some((child) => route.path === child.path) ?? false
}

function navigate(path: string): void {
  if (route.path !== path) {
    void router.push(path)
  }
}
</script>

<style scoped>
.app-nav {
  display: flex;
  align-items: center;
  gap: 2px;
}

.app-nav__item {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 36px;
  padding: 0 12px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: var(--td-color-text-secondary);
  font-size: 14px;
  line-height: 1;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.15s ease, background-color 0.15s ease;
}

.app-nav__item:hover {
  color: var(--td-color-text);
  background: var(--td-color-border-light);
}

.app-nav__item--active {
  color: var(--td-color-primary);
  background: var(--td-color-primary-light);
  font-weight: 600;
}

.app-nav__icon {
  font-size: 16px;
}

.app-nav__chevron {
  font-size: 11px;
  opacity: 0.65;
}

.app-nav :global(.app-nav__dropdown-item--active) {
  color: var(--td-color-primary);
  font-weight: 600;
}
</style>
