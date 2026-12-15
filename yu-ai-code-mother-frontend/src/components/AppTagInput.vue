<template>
  <div class="app-tag-input">
    <a-select
      :value="tags"
      mode="tags"
      :options="tagOptions"
      :max-tag-count="'responsive'"
      placeholder="输入标签后按回车，最多添加 5 个"
      @update:value="handleTagsUpdate"
    />

    <div class="recommended-row">
      <span class="recommended-label">常用标签</span>
      <div class="recommended-tags">
        <button
          v-for="tag in RECOMMENDED_APP_TAGS"
          :key="tag"
          type="button"
          class="recommended-tag"
          :class="{ 'recommended-tag--selected': tags.includes(tag) }"
          :disabled="!tags.includes(tag) && tags.length >= MAX_APP_TAGS"
          @click="toggleRecommendedTag(tag)"
        >
          <span v-if="tags.includes(tag)">✓</span>
          {{ tag }}
        </button>
      </div>
      <span class="tag-count">{{ tags.length }}/{{ MAX_APP_TAGS }}</span>
    </div>
    <div class="tag-tip">
      单个标签最多 {{ MAX_APP_TAG_LENGTH }} 个字符，标签之间不能重复。
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { message } from 'ant-design-vue'
import {
  MAX_APP_TAG_LENGTH,
  MAX_APP_TAGS,
  RECOMMENDED_APP_TAGS,
  normalizeAppTags,
  validateTagDraft,
} from '@/constants/appTags'

const tags = defineModel<string[]>('tags', {
  default: () => [],
})

const tagOptions = computed(() =>
  RECOMMENDED_APP_TAGS.map((tag) => ({
    label: tag,
    value: tag,
  })),
)

const handleTagsUpdate = (values: string[]) => {
  const expanded = values.flatMap((value) =>
    value
      .split(/[,，]/)
      .map((item) => item.trim())
      .filter(Boolean),
  )
  const { tags: normalized, rejected } = validateTagDraft(expanded)
  if (rejected.length) {
    message.warning(`标签需为 1-${MAX_APP_TAG_LENGTH} 个字符，最多添加 ${MAX_APP_TAGS} 个`)
  }
  tags.value = normalized
}

const toggleRecommendedTag = (tag: string) => {
  if (tags.value.includes(tag)) {
    tags.value = tags.value.filter((item) => item !== tag)
    return
  }
  if (tags.value.length >= MAX_APP_TAGS) {
    message.warning(`最多添加 ${MAX_APP_TAGS} 个标签`)
    return
  }
  tags.value = normalizeAppTags([...tags.value, tag])
}
</script>

<style scoped>
.app-tag-input {
  width: 100%;
}

.recommended-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-top: 10px;
}

.recommended-label {
  flex: none;
  padding-top: 4px;
  color: #667085;
  font-size: 12px;
}

.recommended-tags {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-wrap: wrap;
  gap: 6px;
}

.recommended-tag {
  padding: 2px 9px;
  color: #475467;
  font-size: 12px;
  line-height: 20px;
  border: 1px solid #dce3ee;
  border-radius: 999px;
  background: #f8fafc;
  cursor: pointer;
  transition:
    color 0.2s ease,
    border-color 0.2s ease,
    background-color 0.2s ease;
}

.recommended-tag:hover:not(:disabled),
.recommended-tag--selected {
  color: #1677ff;
  border-color: #91caff;
  background: #eaf4ff;
}

.recommended-tag:disabled {
  color: #c0c7d2;
  cursor: not-allowed;
  background: #fafafa;
}

.tag-count {
  flex: none;
  padding-top: 4px;
  color: #98a2b3;
  font-size: 12px;
}

.tag-tip {
  margin-top: 7px;
  color: #98a2b3;
  font-size: 12px;
}
</style>
