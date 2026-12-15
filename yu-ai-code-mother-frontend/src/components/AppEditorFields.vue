<template>
  <a-form-item label="应用名称" name="appName">
    <a-input
      v-model:value="appName"
      :maxlength="50"
      show-count
      placeholder="请输入应用名称"
    />
  </a-form-item>

  <template v-if="adminMode">
    <a-form-item label="应用封面" name="cover">
      <a-input v-model:value="cover" placeholder="请输入封面图片 URL，可为空" />
    </a-form-item>
    <a-form-item label="优先级" name="priority">
      <a-input-number
        v-model:value="priority"
        class="full-width"
        :min="0"
        :max="999"
      />
      <div class="field-tip">优先级设为 99 后，应用会显示在首页精选列表中。</div>
    </a-form-item>
  </template>

  <a-form-item label="应用标签" name="tags">
    <AppTagInput v-model:tags="tags" />
  </a-form-item>
</template>

<script setup lang="ts">
import AppTagInput from '@/components/AppTagInput.vue'

defineProps<{
  adminMode?: boolean
}>()

const appName = defineModel<string>('appName', { required: true })
const cover = defineModel<string>('cover', { default: '' })
const priority = defineModel<number | undefined>('priority', { default: 0 })
const tags = defineModel<string[]>('tags', { default: () => [] })
</script>

<style scoped>
.full-width {
  width: 100%;
}

.field-tip {
  margin-top: 6px;
  color: #98a2b3;
  font-size: 12px;
}
</style>
