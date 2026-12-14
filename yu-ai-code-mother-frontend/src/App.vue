<script setup lang="ts">
// 1. 引入 Ant Design Vue 的中文语言包
import zhCN from 'ant-design-vue/es/locale/zh_CN'
// 2. 引入 dayjs 及其中文语言包
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'

// 3. 设置 dayjs 为中文，影响日期组件
dayjs.locale('zh-cn')

// 4. 将中文语言包赋值给 locale 变量
const locale = zhCN
</script>

<template>
  <!-- 用 a-config-provider 包裹整个应用，:locale 绑定中文包 -->
  <a-config-provider :locale="locale">
    <router-view />
  </a-config-provider>
</template>

<style></style>
