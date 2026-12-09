<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'

import { healthCheck } from '@/api/healthController.ts'

healthCheck().then((res) => {
  console.log(res)
})


// 1. 引入 Ant Design Vue 的中文语言包
import zhCN from 'ant-design-vue/es/locale/zh_CN';
// 2. 引入 dayjs 及其中文语言包
import dayjs from 'dayjs';
import 'dayjs/locale/zh-cn';
import { useLoginUserStore } from '@/stores/loginUser.ts'

// 3. 设置 dayjs 为中文，影响日期组件
dayjs.locale('zh-cn');

// 4. 将中文语言包赋值给 locale 变量
const locale = zhCN;

const loginUserStore = useLoginUserStore();
loginUserStore.fetchLoginUser();

</script>

<template>
  <!-- 用 a-config-provider 包裹整个应用，:locale 绑定中文包 -->
  <a-config-provider :locale="locale">
    <router-view />
    <!-- 或你的根组件，如 <App /> -->
  </a-config-provider>
  <!--BasicLayout /-->
</template>

<style></style>
