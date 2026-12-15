<template>
  <div class="app-manage-page">
    <a-card :bordered="false" class="search-card">
      <a-form layout="vertical" :model="searchParams" @finish="doSearch">
        <a-row :gutter="[16, 0]">
          <a-col :xs="24" :sm="12" :lg="6">
            <a-form-item label="应用 ID">
              <a-input
                v-model:value="searchParams.id"
                inputmode="numeric"
                allow-clear
                placeholder="请输入完整应用 ID"
              />
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12" :lg="6">
            <a-form-item label="应用名称">
              <a-input v-model:value="searchParams.appName" allow-clear placeholder="支持模糊查询" />
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12" :lg="6">
            <a-form-item label="应用标签">
              <a-select
                v-model:value="searchParams.tag"
                allow-clear
                show-search
                :options="tagSelectOptions"
                placeholder="请选择标签"
                @change="doSearch"
              >
                <template #notFoundContent>
                  <span>暂无可选标签</span>
                </template>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12" :lg="6">
            <a-form-item label="优先级">
              <a-input-number
                v-model:value="searchParams.priority"
                class="full-width"
                :min="0"
                placeholder="99 为精选"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-collapse v-model:activeKey="advancedActiveKeys" ghost class="filter-collapse">
          <a-collapse-panel key="advanced" header="更多筛选条件">
            <a-row :gutter="[16, 0]">
              <a-col :xs="24" :sm="12" :lg="6">
                <a-form-item label="用户 ID">
                  <a-input
                    v-model:value="searchParams.userId"
                    inputmode="numeric"
                    allow-clear
                    placeholder="请输入完整用户 ID"
                  />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :sm="12" :lg="6">
                <a-form-item label="生成类型">
                  <a-input
                    v-model:value="searchParams.codeGenType"
                    allow-clear
                    placeholder="如 multi_file"
                  />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :sm="12" :lg="6">
                <a-form-item label="部署 Key">
                  <a-input
                    v-model:value="searchParams.deployKey"
                    allow-clear
                    placeholder="请输入部署 Key"
                  />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :sm="12" :lg="6">
                <a-form-item label="封面地址">
                  <a-input
                    v-model:value="searchParams.cover"
                    allow-clear
                    placeholder="支持模糊查询"
                  />
                </a-form-item>
              </a-col>
              <a-col :xs="24" :sm="12" :lg="6">
                <a-form-item label="初始提示词">
                  <a-input
                    v-model:value="searchParams.initPrompt"
                    allow-clear
                    placeholder="支持模糊查询"
                  />
                </a-form-item>
              </a-col>
            </a-row>
          </a-collapse-panel>
        </a-collapse>

        <div class="search-actions">
          <a-button type="primary" html-type="submit">查询</a-button>
          <a-button @click="resetSearch">重置</a-button>
        </div>
      </a-form>
    </a-card>

    <a-card :bordered="false" class="table-card">
      <div class="table-heading">
        <div>
          <h2>应用管理</h2>
          <p>管理员可以查看、编辑、删除平台上的任意应用。</p>
        </div>
        <a-tag color="blue">共 {{ total }} 个应用</a-tag>
      </div>

      <a-table
        :columns="columns"
        :data-source="dataList"
        :pagination="pagination"
        :loading="loading"
        :scroll="{ x: 1450 }"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'appName'">
            <div class="app-name-cell">
              <a-avatar shape="square" :size="38" :src="record.cover">
                {{ getAppInitial(record) }}
              </a-avatar>
              <div>
                <strong>{{ getAppDisplayName(record) }}</strong>
                <span>{{ record.codeGenType || '-' }}</span>
              </div>
            </div>
          </template>

          <template v-else-if="column.dataIndex === 'initPrompt'">
            <a-tooltip :title="record.initPrompt">
              <div class="prompt-cell">{{ record.initPrompt || '-' }}</div>
            </a-tooltip>
          </template>

          <template v-else-if="column.dataIndex === 'tags'">
            <div v-if="getAppTags(record).length" class="tags-cell">
              <a-tag
                v-for="tag in getAppTags(record).slice(0, 3)"
                :key="tag"
                color="blue"
              >
                {{ tag }}
              </a-tag>
              <span v-if="getAppTags(record).length > 3" class="more-tags">
                +{{ getAppTags(record).length - 3 }}
              </span>
            </div>
            <span v-else>-</span>
          </template>

          <template v-else-if="column.dataIndex === 'user'">
            <div class="user-cell">
              <a-avatar :size="26" :src="record.user?.userAvatar">
                {{ record.user?.userName?.slice(0, 1) || '用' }}
              </a-avatar>
              <span>{{ record.user?.userName || record.user?.userAccount || '-' }}</span>
            </div>
          </template>

          <template v-else-if="column.dataIndex === 'priority'">
            <a-tag :color="record.priority === GOOD_APP_PRIORITY ? 'gold' : 'default'">
              {{ record.priority === GOOD_APP_PRIORITY ? '精选 · 99' : record.priority ?? 0 }}
            </a-tag>
          </template>

          <template v-else-if="column.dataIndex === 'deployKey'">
            <span class="mono-text">{{ record.deployKey || '未部署' }}</span>
          </template>

          <template v-else-if="column.dataIndex === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>

          <template v-else-if="column.dataIndex === 'action'">
            <a-space>
              <a-button type="link" @click="editApp(record)">编辑</a-button>
              <a-button
                v-if="record.priority !== GOOD_APP_PRIORITY"
                type="link"
                @click="featureApp(record)"
              >
                精选
              </a-button>
              <a-button v-else type="link" @click="unfeatureApp(record)">
                取消精选
              </a-button>
              <a-button type="link" danger @click="deleteAppItem(record)">删除</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import type { TablePaginationConfig } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  deleteAppByAdmin,
  getAllAppTags,
  listAppVoByPageByAdmin,
  updateAppByAdmin,
} from '@/api/appController'
import {
  GOOD_APP_PRIORITY,
  getAppDisplayName,
  getAppInitial,
} from '@/utils/app'
import { normalizeAppTags, normalizeTagOptions } from '@/constants/appTags'
import { hydrateMissingAppTags } from '@/utils/appTagHydration'

const router = useRouter()
const loading = ref(false)
const dataList = ref<API.AppVO[]>([])
const total = ref(0)
const advancedActiveKeys = ref<string[]>([])
const availableTags = ref<string[]>([])

const defaultSearch = {
  pageNum: 1,
  pageSize: 10,
  sortField: 'createTime',
  sortOrder: 'descend',
  id: undefined as string | undefined,
  appName: '',
  tag: '',
  cover: '',
  initPrompt: '',
  codeGenType: '',
  deployKey: '',
  priority: undefined as number | undefined,
  userId: undefined as string | undefined,
}
const searchParams = reactive<API.AppQueryRequest>({ ...defaultSearch })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 90 },
  { title: '应用', dataIndex: 'appName', width: 230 },
  { title: '标签', dataIndex: 'tags', width: 190 },
  { title: '初始需求', dataIndex: 'initPrompt', width: 260 },
  { title: '创建者', dataIndex: 'user', width: 150 },
  { title: '优先级', dataIndex: 'priority', width: 110 },
  { title: '部署 Key', dataIndex: 'deployKey', width: 130 },
  { title: '创建时间', dataIndex: 'createTime', width: 170 },
  { title: '操作', dataIndex: 'action', width: 240, fixed: 'right' as const },
]

const pagination = computed(() => ({
  current: searchParams.pageNum ?? 1,
  pageSize: searchParams.pageSize ?? 10,
  total: total.value,
  showSizeChanger: true,
  pageSizeOptions: ['10', '20', '50', '100'],
  showTotal: (count: number) => `共 ${count} 条`,
}))

const formatTime = (time?: string) => (time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-')
const getAppTags = (record: API.AppVO) => normalizeAppTags(record.tags)
const tagSelectOptions = computed(() =>
  availableTags.value.map((tag) => ({
    label: tag,
    value: tag,
  })),
)

const loadAvailableTags = async () => {
  try {
    const response = await getAllAppTags()
    if (response.data.code === 0) {
      availableTags.value = normalizeTagOptions(response.data.data)
    }
  } catch {
    availableTags.value = []
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const params: API.AppQueryRequest = { ...searchParams }
    if (!params.id) {
      delete params.id
    }
    if (!params.userId) {
      delete params.userId
    }
    if (!params.tag?.trim()) {
      delete params.tag
    } else {
      params.tag = params.tag.trim()
    }
    const res = await listAppVoByPageByAdmin(params)
    if (res.data.code === 0 && res.data.data) {
      dataList.value = res.data.data.records || []
      await hydrateMissingAppTags(dataList.value)
      total.value = Number(res.data.data.totalRow) || 0
    } else {
      message.error(res.data.message || '获取应用列表失败')
    }
  } catch {
    message.error('获取应用列表失败')
  } finally {
    loading.value = false
  }
}

const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

const resetSearch = () => {
  Object.assign(searchParams, defaultSearch)
  fetchData()
}

const handleTableChange = (page: TablePaginationConfig) => {
  searchParams.pageNum = page.current ?? 1
  searchParams.pageSize = page.pageSize ?? 10
  fetchData()
}

const editApp = (record: API.AppVO) => {
  router.push({ name: 'adminAppEdit', params: { id: record.id } })
}

const featureApp = (record: API.AppVO) => {
  Modal.confirm({
    title: '设为精选应用',
    content: `确定将“${getAppDisplayName(record)}”设为精选吗？`,
    okText: '设为精选',
    cancelText: '取消',
    async onOk() {
      const res = await updateAppByAdmin({
        id: record.id,
        appName: record.appName,
        cover: record.cover,
        priority: GOOD_APP_PRIORITY,
        tags: normalizeAppTags(record.tags),
      })
      if (res.data.code !== 0) {
        message.error(res.data.message || '设置失败')
        return
      }
      message.success('已设为精选应用')
      fetchData()
    },
  })
}

const unfeatureApp = (record: API.AppVO) => {
  Modal.confirm({
    title: '取消精选应用',
    content: `确定取消“${getAppDisplayName(record)}”的精选状态吗？`,
    okText: '取消精选',
    cancelText: '保留精选',
    async onOk() {
      const res = await updateAppByAdmin({
        id: record.id,
        appName: record.appName,
        cover: record.cover,
        priority: 0,
        tags: normalizeAppTags(record.tags),
      })
      if (res.data.code !== 0) {
        message.error(res.data.message || '取消精选失败')
        return
      }
      message.success('已取消精选')
      fetchData()
    },
  })
}

const deleteAppItem = (record: API.AppVO) => {
  Modal.confirm({
    title: '删除应用',
    content: `确定删除“${getAppDisplayName(record)}”吗？此操作不可恢复。`,
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      const res = await deleteAppByAdmin({ id: record.id })
      if (res.data.code !== 0) {
        message.error(res.data.message || '删除失败')
        return
      }
      message.success('删除成功')
      if (dataList.value.length === 1 && (searchParams.pageNum ?? 1) > 1) {
        searchParams.pageNum = (searchParams.pageNum ?? 1) - 1
      }
      fetchData()
    },
  })
}

onMounted(() => {
  loadAvailableTags()
  fetchData()
})
</script>

<style scoped>
.app-manage-page {
  padding-bottom: 32px;
}

.search-card,
.table-card {
  border: 1px solid #e8ebf2;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(34, 48, 76, 0.04);
}

.table-card {
  margin-top: 16px;
}

.full-width {
  width: 100%;
}

.filter-collapse {
  margin: -4px 0 10px;
}

.filter-collapse :deep(.ant-collapse-header) {
  padding: 8px 0 !important;
  color: #667085;
}

.filter-collapse :deep(.ant-collapse-content-box) {
  padding: 10px 0 0 !important;
}

.search-actions {
  display: flex;
  gap: 8px;
}

.table-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.table-heading h2 {
  margin: 0;
  color: #172033;
  font-size: 20px;
}

.table-heading p {
  margin: 4px 0 0;
  color: #667085;
}

.app-name-cell,
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.app-name-cell > div {
  display: flex;
  min-width: 0;
  flex-direction: column;
}

.app-name-cell strong {
  overflow: hidden;
  color: #1d2939;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-name-cell span {
  color: #98a2b3;
  font-size: 12px;
}

.prompt-cell {
  overflow: hidden;
  color: #667085;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tags-cell {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.tags-cell :deep(.ant-tag) {
  margin: 0;
}

.more-tags {
  color: #98a2b3;
  font-size: 12px;
}

.user-cell span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mono-text {
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12px;
}

@media (max-width: 640px) {
  .table-heading {
    flex-direction: column;
  }
}
</style>
