<template>
  <article
    class="app-card"
    role="button"
    tabindex="0"
    @click="handleOpen"
    @keydown.enter="handleOpen"
  >
    <div class="app-cover">
      <img v-if="app.cover" :src="app.cover" :alt="getAppDisplayName(app)" />
      <div v-else class="cover-placeholder">
        <span class="cover-mark">{{ getAppInitial(app) }}</span>
        <span class="cover-grid"></span>
      </div>
      <a-tag v-if="app.priority === GOOD_APP_PRIORITY" color="gold" class="featured-tag">
        精选
      </a-tag>
    </div>

    <div class="app-card-body">
      <div class="app-title-row">
        <h3 class="app-name" :title="getAppDisplayName(app)">
          {{ getAppDisplayName(app) }}
        </h3>
        <span class="app-id">#{{ app.id }}</span>
      </div>
      <p class="app-prompt" :title="app.initPrompt">{{ app.initPrompt || '暂无应用介绍' }}</p>

      <div class="app-tags">
        <a-tag v-if="primaryTag" color="blue">{{ primaryTag }}</a-tag>
        <a-tag v-else>未分类</a-tag>
      </div>

      <div class="app-meta">
        <div class="creator">
          <a-avatar :size="24" :src="app.user?.userAvatar">
            {{ app.user?.userName?.slice(0, 1) || '用' }}
          </a-avatar>
          <span>{{ app.user?.userName || app.user?.userAccount || '应用创作者' }}</span>
        </div>
        <span class="time">{{ formatTime(app.createTime) }}</span>
      </div>

      <div class="app-actions" @click.stop @keydown.stop>
        <a-button
          html-type="button"
          size="small"
          type="primary"
          @click.stop="handleOpen"
        >
          查看对话
        </a-button>
        <a-button
          v-if="app.deployKey?.trim()"
          html-type="button"
          size="small"
          @click.stop="handleViewWork"
        >
          查看作品
        </a-button>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import dayjs from 'dayjs'
import {
  GOOD_APP_PRIORITY,
  getAppDisplayName,
  getAppInitial,
} from '@/utils/app'
import { normalizeAppTags } from '@/constants/appTags'

const props = defineProps<{
  app: API.AppVO
}>()

const emit = defineEmits<{
  open: [app: API.AppVO]
  view: [app: API.AppVO]
}>()

const appTags = computed(() => normalizeAppTags(props.app.tags))
const primaryTag = computed(() => appTags.value[0] || '')

const handleOpen = () => {
  emit('open', props.app)
}

const handleViewWork = () => {
  if (props.app.deployKey) {
    emit('view', props.app)
  }
}

const formatTime = (time?: string) => (time ? dayjs(time).format('YYYY-MM-DD') : '刚刚创建')
</script>

<style scoped>
.app-card {
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
  background: #fff;
  border: 1px solid #e8ebf2;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(34, 48, 76, 0.05);
  cursor: pointer;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.app-card:hover {
  transform: translateY(-4px);
  border-color: #bcd4ff;
  box-shadow: 0 16px 36px rgba(22, 119, 255, 0.12);
}

.app-card:focus-visible {
  outline: 3px solid rgba(22, 119, 255, 0.25);
  outline-offset: 2px;
}

.app-cover {
  position: relative;
  height: 138px;
  overflow: hidden;
  background: #eef4ff;
}

.app-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  position: relative;
  display: grid;
  width: 100%;
  height: 100%;
  place-items: center;
  overflow: hidden;
  background:
    radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.9), transparent 34%),
    linear-gradient(135deg, #dbeafe 0%, #eef2ff 48%, #fce7f3 100%);
}

.cover-grid {
  position: absolute;
  inset: 0;
  opacity: 0.3;
  background-image:
    linear-gradient(rgba(74, 114, 220, 0.16) 1px, transparent 1px),
    linear-gradient(90deg, rgba(74, 114, 220, 0.16) 1px, transparent 1px);
  background-size: 24px 24px;
}

.cover-mark {
  position: relative;
  z-index: 1;
  display: grid;
  width: 58px;
  height: 58px;
  place-items: center;
  color: #fff;
  font-size: 26px;
  font-weight: 700;
  border-radius: 18px;
  background: linear-gradient(145deg, #1677ff, #7047eb);
  box-shadow: 0 10px 24px rgba(86, 88, 211, 0.3);
}

.featured-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  margin: 0;
}

.app-card-body {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 16px;
}

.app-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.app-name {
  flex: 1;
  min-width: 0;
  margin: 0;
  overflow: hidden;
  color: #182230;
  font-size: 16px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-id {
  flex: none;
  color: #98a2b3;
  font-size: 12px;
}

.app-prompt {
  display: -webkit-box;
  min-height: 40px;
  margin: 8px 0 14px;
  overflow: hidden;
  color: #667085;
  font-size: 13px;
  line-height: 20px;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.app-tags {
  display: flex;
  min-height: 22px;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  margin: -4px 0 12px;
}

.app-tags :deep(.ant-tag) {
  margin: 0;
  font-size: 11px;
  line-height: 19px;
}

.app-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid #f0f2f5;
}

.creator {
  display: flex;
  align-items: center;
  min-width: 0;
  gap: 8px;
  color: #475467;
  font-size: 12px;
}

.creator span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.time {
  flex: none;
  color: #98a2b3;
  font-size: 12px;
}

.app-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 12px;
  opacity: 0;
  pointer-events: none;
  transform: translateY(6px);
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.app-card:hover .app-actions,
.app-card:focus-within .app-actions {
  opacity: 1;
  pointer-events: auto;
  transform: translateY(0);
}

@media (hover: none) {
  .app-actions {
    opacity: 1;
    pointer-events: auto;
    transform: none;
  }
}
</style>
