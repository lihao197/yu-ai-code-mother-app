<template>
  <div class="version-code-view">
    <div class="code-meta">
      <span>{{ title }}</span>
      <span v-if="!loading && content">共 {{ lines.length }} 行</span>
    </div>

    <div v-if="loading" class="code-state">
      <a-spin />
      <span>正在读取版本代码…</span>
    </div>
    <a-empty v-else-if="!content" class="code-state" description="该版本暂无可展示的代码" />
    <div v-else class="code-scroll">
      <div v-for="(line, index) in lines" :key="index" class="code-line">
        <span class="line-number">{{ index + 1 }}</span>
        <code>{{ line || ' ' }}</code>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  content: string
  title: string
  loading?: boolean
}>()

const lines = computed(() => props.content.replace(/\r\n/g, '\n').split('\n'))
</script>

<style scoped>
.version-code-view {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  background: #101827;
}

.code-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 9px 14px;
  color: #aebdd8;
  font-size: 12px;
  border-bottom: 1px solid #26344d;
  background: #162033;
}

.code-state {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 12px;
  color: #9fb0ce;
}

.code-scroll {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 8px 0 16px;
}

.code-line {
  display: flex;
  min-width: max-content;
  color: #dbe6fa;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
  font-size: 12px;
  line-height: 1.65;
}

.line-number {
  position: sticky;
  left: 0;
  width: 52px;
  padding-right: 12px;
  color: #64748b;
  text-align: right;
  user-select: none;
  background: #101827;
}

.code-line code {
  padding-right: 18px;
  white-space: pre;
  font-family: inherit;
}
</style>
