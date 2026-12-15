<template>
  <a-popover v-model:open="open" trigger="click" placement="bottomRight">
    <template #content>
      <div class="app-detail-popover">
        <div class="detail-heading">应用基础信息</div>

        <div class="detail-row detail-row--first">
          <span>应用名称</span>
          <strong>{{ getAppDisplayName(app) }}</strong>
        </div>

        <div class="detail-row detail-row--tags">
          <span>应用标签</span>
          <div v-if="appTags.length" class="detail-tags">
            <a-tag v-for="tag in appTags" :key="tag" color="blue">{{ tag }}</a-tag>
          </div>
          <span v-else class="empty-tags">未设置</span>
        </div>

        <div class="detail-creator">
          <a-avatar :size="42" :src="app?.user?.userAvatar">
            {{ app?.user?.userName?.slice(0, 1) || '创' }}
          </a-avatar>
          <div class="creator-info">
            <span>创建者</span>
            <strong>{{ app?.user?.userName || app?.user?.userAccount || '未知用户' }}</strong>
          </div>
        </div>

        <div class="detail-row">
          <span>创建时间</span>
          <strong>{{ formatTime(app?.createTime) }}</strong>
        </div>

        <div v-if="canManage" class="detail-actions">
          <a-button type="primary" @click="handleEdit">修改</a-button>
          <a-button danger @click="handleDelete">删除</a-button>
        </div>
      </div>
    </template>
    <a-button :disabled="disabled || !app">应用详情</a-button>
  </a-popover>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import dayjs from 'dayjs'
import { getAppDisplayName } from '@/utils/app'
import { normalizeAppTags } from '@/constants/appTags'

const props = defineProps<{
  app?: API.AppVO
  canManage?: boolean
  disabled?: boolean
}>()

const emit = defineEmits<{
  edit: []
  delete: []
}>()

const open = ref(false)
const appTags = computed(() => normalizeAppTags(props.app?.tags))

const formatTime = (time?: string) => (time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '未知时间')

const handleEdit = () => {
  open.value = false
  emit('edit')
}

const handleDelete = () => {
  open.value = false
  emit('delete')
}
</script>

<style scoped>
.app-detail-popover {
  width: 288px;
  padding: 4px 2px;
}

.detail-heading {
  margin-bottom: 16px;
  color: #1d2939;
  font-size: 14px;
  font-weight: 650;
}

.detail-creator {
  display: flex;
  align-items: center;
  gap: 12px;
}

.creator-info {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 2px;
}

.creator-info span,
.detail-row > span {
  color: #98a2b3;
  font-size: 12px;
}

.creator-info strong {
  overflow: hidden;
  color: #344054;
  font-size: 14px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-top: 14px;
  margin-top: 14px;
  border-top: 1px solid #eef0f5;
}

.detail-row--first {
  padding-top: 0;
  margin-top: 0;
  border-top: 0;
}

.detail-row--tags {
  align-items: flex-start;
}

.detail-row > strong {
  max-width: 190px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-tags {
  display: flex;
  max-width: 190px;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 4px;
}

.detail-tags :deep(.ant-tag) {
  margin: 0;
}

.empty-tags {
  color: #98a2b3;
  font-size: 13px;
}

.detail-row strong {
  color: #475467;
  font-size: 13px;
  font-weight: 500;
}

.detail-actions {
  display: flex;
  gap: 10px;
  padding-top: 14px;
  margin-top: 14px;
  border-top: 1px solid #eef0f5;
}

.detail-actions :deep(.ant-btn) {
  flex: 1;
}
</style>
