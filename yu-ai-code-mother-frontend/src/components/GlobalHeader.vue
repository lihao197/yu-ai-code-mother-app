<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import type { MenuProps } from 'ant-design-vue'

const router = useRouter()

const selectedKeys = ref<string[]>([router.currentRoute.value.path])

router.afterEach((to) => {
  selectedKeys.value = [to.path]
})

const menuItems: MenuProps['items'] = [
  {
    key: '/',
    label: '首页',
    title: '首页',
  },
  {
    key: '/about',
    label: '关于',
    title: '关于',
  },
]

const handleMenuClick: MenuProps['onClick'] = ({ key }) => {
  if (typeof key === 'string' && key.startsWith('/')) {
    router.push(key)
  }
}
</script>

<template>
  <div class="global-header">
    <a-row :wrap="false" align="middle">
      <a-col flex="none">
        <RouterLink to="/" class="header-left">
          <img class="logo" src="@/assets/logo.png" alt="logo" />
          <span class="site-title">LCP 的AI全代码生成项目</span>
        </RouterLink>
      </a-col>
      <a-col flex="auto" class="header-menu-col">
        <a-menu
          v-model:selectedKeys="selectedKeys"
          mode="horizontal"
          :items="menuItems"
          @click="handleMenuClick"
        />
      </a-col>
      <a-col flex="none">
        <div class="header-right">
          <a-button type="primary">登录</a-button>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<style scoped>
.global-header {
  width: 100%;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  margin-right: 24px;
  color: inherit;
  text-decoration: none;
}

.logo {
  height: 40px;
  width: 40px;
  object-fit: contain;
  margin-right: 10px;
}

.site-title {
  font-size: 18px;
  font-weight: 600;
  color: #1677ff;
  white-space: nowrap;
}

.header-menu-col :deep(.ant-menu) {
  line-height: 64px;
  border-bottom: none;
  background: transparent;
}

.header-right {
  margin-left: 16px;
}

@media (max-width: 768px) {
  .global-header {
    padding: 0 12px;
  }

  .site-title {
    display: none;
  }

  .header-left {
    margin-right: 8px;
  }

  .logo {
    height: 32px;
    width: 32px;
    margin-right: 0;
  }
}
</style>
