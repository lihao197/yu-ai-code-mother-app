<template>
  <a-layout class="basic-layout">
    <!-- 顶部导航栏 -->
    <GlobalHeader />

    <!-- 主要内容区域 -->
    <a-layout-content
      class="main-content"
      :class="{ 'main-content--fluid': route.meta.fluid }"
    >
      <router-view />
    </a-layout-content>

    <!-- 底部版权信息 -->
    <GlobalFooter v-if="!route.meta.hideFooter" />
  </a-layout>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalFooter from '@/components/GlobalFooter.vue'

const route = useRoute()
</script>

<style scoped>
.basic-layout {
  min-height: 100vh;
  background: #f5f7fb;
}

.main-content {
  width: min(1280px, calc(100% - 48px));
  min-height: calc(100vh - 64px);
  padding: 24px;
  margin: 0 auto;
  background: transparent;
}

.main-content--fluid {
  width: 100%;
  padding: 0;
}
</style>
