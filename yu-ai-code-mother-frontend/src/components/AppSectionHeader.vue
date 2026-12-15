<template>
  <div class="section-heading">
    <div>
      <div class="section-title-row">
        <h2>{{ title }}</h2>
        <a-tag v-if="hasBadge" :color="badgeColor">{{ badge }}</a-tag>
      </div>
      <p>{{ description }}</p>
    </div>
    <div class="section-filters">
      <a-input-search
        v-model:value="searchValue"
        class="section-search"
        allow-clear
        enter-button="搜索"
        :placeholder="searchPlaceholder"
        @search="emit('search')"
      />
      <a-auto-complete
        v-model:value="tagValue"
        class="tag-filter"
        allow-clear
        :options="tagSelectOptions"
        placeholder="按标签筛选"
        @keyup.enter="emit('search')"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    title: string
    description: string
    badge?: string | number
    badgeColor?: string
    searchPlaceholder?: string
    tagOptions?: string[]
  }>(),
  {
    badgeColor: 'default',
    searchPlaceholder: '按应用名称搜索',
    tagOptions: () => [],
  },
)

const emit = defineEmits<{
  search: []
}>()

const searchValue = defineModel<string>('searchValue', { default: '' })
const tagValue = defineModel<string>('tagValue', { default: '' })
const hasBadge = computed(() => props.badge !== undefined && props.badge !== '')
const tagSelectOptions = computed(() =>
  props.tagOptions.map((tag) => ({
    label: `# ${tag}`,
    value: tag,
  })),
)
</script>

<style scoped>
.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 20px;
}

.section-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-heading h2 {
  margin: 0;
  color: #172033;
  font-size: 24px;
  font-weight: 650;
}

.section-heading p {
  margin: 6px 0 0;
  color: #667085;
}

.section-search {
  width: 280px;
}

.section-filters {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tag-filter {
  width: 170px;
}

@media (max-width: 820px) {
  .section-heading {
    align-items: stretch;
    flex-direction: column;
  }

  .section-filters {
    align-items: stretch;
    flex-direction: column;
  }

  .section-search,
  .tag-filter {
    width: 100%;
  }
}
</style>
