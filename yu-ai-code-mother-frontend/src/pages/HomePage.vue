<template>
  <main class="home-page">
    <section class="hero">
      <div class="hero-glow hero-glow--left"></div>
      <div class="hero-glow hero-glow--right"></div>
      <div class="hero-content">
        <a-tag class="hero-tag">AI 应用生成平台</a-tag>
        <h1>把想法说出来，让 AI 帮你做成网站</h1>
        <p class="hero-subtitle">描述你的应用创意，AI 会生成页面、完善交互，并实时展示最终效果。</p>

        <div class="prompt-box">
          <a-textarea
            v-model:value="prompt"
            class="prompt-input"
            :auto-size="{ minRows: 3, maxRows: 6 }"
            :maxlength="1000"
            show-count
            placeholder="帮我创建个人博客网站"
            @keydown.ctrl.enter.prevent="handleCreate"
            @keydown.meta.enter.prevent="handleCreate"
          />
          <div class="prompt-footer">
            <a-button
              type="primary"
              size="large"
              :loading="creating"
              :disabled="!prompt.trim()"
              @click="handleCreate"
            >
              开始生成
            </a-button>
          </div>
        </div>

        <div class="quick-prompts">
          <div class="quick-heading">试试这些常见需求</div>
          <div class="quick-grid">
            <button
              v-for="(example, index) in quickPrompts"
              :key="example.title"
              type="button"
              class="quick-prompt-card"
              @click="applyQuickPrompt(example.prompt)"
            >
              <span class="quick-index">{{ String(index + 1).padStart(2, '0') }}</span>
              <span class="quick-copy">
                <strong>{{ example.title }}</strong>
                <span>{{ example.prompt }}</span>
              </span>
            </button>
          </div>
        </div>
      </div>
    </section>

    <section class="app-section">
      <AppSectionHeader
        v-model:search-value="myQuery.appName"
        v-model:tag-value="myQuery.tag"
        title="我的应用"
        description="继续完善你的创意，或管理已经生成的应用。"
        :badge="loginUserStore.loginUser.id ? myTotal : undefined"
        :tag-options="availableTags"
        badge-color="blue"
        @search="searchMyApps"
      />

      <div v-if="!loginUserStore.loginUser.id" class="login-empty">
        <div class="empty-symbol">AI</div>
        <div>
          <h3>登录后查看你的应用</h3>
          <p>你的每一次生成都会保存在个人应用列表中。</p>
        </div>
        <a-button type="primary" @click="goToLogin">立即登录</a-button>
      </div>

      <template v-else>
        <a-spin :spinning="myLoading">
          <div v-if="myApps.length" class="app-grid">
            <AppCard
              v-for="app in myApps"
              :key="app.id"
              :app="app"
              @open="openApp"
              @view="viewWork"
            />
          </div>
          <a-empty v-else class="section-empty" description="还没有应用，输入一个想法开始创作吧" />
        </a-spin>

        <div v-if="myTotal > myQuery.pageSize" class="pagination-row">
          <a-pagination
            :current="myQuery.pageNum"
            :page-size="myQuery.pageSize"
            :total="myTotal"
            show-less-items
            @change="changeMyPage"
          />
        </div>
      </template>
    </section>

    <section class="app-section featured-section">
      <AppSectionHeader
        v-model:search-value="goodQuery.appName"
        v-model:tag-value="goodQuery.tag"
        title="精选应用"
        description="看看其他创作者用 AI 实现了哪些有意思的想法。"
        badge="灵感发现"
        :tag-options="availableTags"
        badge-color="gold"
        @search="searchGoodApps"
      />

      <a-spin :spinning="goodLoading">
        <div v-if="goodApps.length" class="app-grid">
          <AppCard
            v-for="app in goodApps"
            :key="app.id"
            :app="app"
            @open="openApp"
            @view="viewWork"
          />
        </div>
        <a-empty v-else class="section-empty" description="暂时还没有精选应用" />
      </a-spin>

      <div v-if="goodTotal > goodQuery.pageSize" class="pagination-row">
        <a-pagination
          :current="goodQuery.pageNum"
          :page-size="goodQuery.pageSize"
          :total="goodTotal"
          show-less-items
          @change="changeGoodPage"
        />
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import AppCard from '@/components/AppCard.vue'
import AppSectionHeader from '@/components/AppSectionHeader.vue'
import {
  addApp,
  getAllAppTags,
  listGoodAppVoByPage,
  listMyAppVoByPage,
} from '@/api/appController'
import { useLoginUserStore } from '@/stores/loginUser'
import { getAppDeployUrl } from '@/utils/app'
import { normalizeTagOptions } from '@/constants/appTags'
import { hydrateMissingAppTags } from '@/utils/appTagHydration'

const router = useRouter()
const loginUserStore = useLoginUserStore()
const prompt = ref('')
const creating = ref(false)
const quickPrompts = [
  {
    title: '个人博客',
    prompt:
      '帮我创建一个现代简洁的个人博客网站，包含首页、文章列表、文章详情、分类标签和关于我页面。首页展示个人介绍、精选文章与最新动态，支持按关键词搜索文章、按标签筛选，并带有深浅主题切换和移动端适配，整体风格使用蓝白渐变与卡片式布局。',
  },
  {
    title: '在线书店',
    prompt:
      '创建一个在线书店网站，包含首页、图书列表、图书详情、购物车和个人中心页面。图书列表支持关键词搜索、分类筛选、价格排序和分页，详情页展示封面、作者、简介、目录与用户评价，购物车可增减数量并计算总价，整体采用清爽的阅读风格并适配手机端。',
  },
  {
    title: '旅行相册',
    prompt:
      '帮我做一个旅行摄影作品展示网站，包含首页、目的地列表、相册详情和旅行攻略页面。首页使用大幅封面和精选目的地推荐，支持按城市、季节和旅行主题筛选照片，相册详情提供图片预览、轮播切换和拍摄信息，并加入攻略搜索与收藏功能，整体简洁大气并适配移动端。',
  },
  {
    title: '企业官网',
    prompt:
      '创建一个科技公司的企业官网，包括首页、产品服务、解决方案、客户案例、新闻资讯和联系我们页面。首页突出品牌价值主张、核心产品数据和客户案例，支持导航锚点滚动、新闻分类筛选、联系表单校验和常见问题折叠展示，整体使用深蓝科技感配色、流畅动效和响应式布局。',
  },
]

const myApps = ref<API.AppVO[]>([])
const myTotal = ref(0)
const myLoading = ref(false)
const myQuery = reactive({
  pageNum: 1,
  pageSize: 20,
  appName: '',
  tag: '',
  sortField: 'createTime',
  sortOrder: 'descend',
})

const goodApps = ref<API.AppVO[]>([])
const goodTotal = ref(0)
const goodLoading = ref(false)
const availableTags = ref<string[]>([])
const goodQuery = reactive({
  pageNum: 1,
  pageSize: 20,
  appName: '',
  tag: '',
  sortField: 'createTime',
  sortOrder: 'descend',
})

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

const goToLogin = () => {
  router.push({ path: '/user/login', query: { redirect: '/' } })
}

const applyQuickPrompt = (value: string) => {
  prompt.value = value
}

const handleCreate = async () => {
  const initPrompt = prompt.value.trim()
  if (!initPrompt || creating.value) {
    return
  }
  if (!loginUserStore.loginUser.id) {
    message.warning('登录后才能创建应用')
    goToLogin()
    return
  }

  creating.value = true
  try {
    const res = await addApp({ initPrompt })
    if (res.data.code !== 0 || !res.data.data) {
      message.error(res.data.message || '创建应用失败')
      return
    }
    prompt.value = ''
    await router.push({
      name: 'appChat',
      params: { id: res.data.data },
      query: { init: '1' },
    })
  } catch {
    message.error('创建应用失败，请稍后重试')
  } finally {
    creating.value = false
  }
}

const loadMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
    myApps.value = []
    myTotal.value = 0
    return
  }
  myLoading.value = true
  try {
    const res = await listMyAppVoByPage({ ...myQuery })
    if (res.data.code === 0 && res.data.data) {
      myApps.value = res.data.data.records || []
      await hydrateMissingAppTags(myApps.value)
      myTotal.value = Number(res.data.data.totalRow) || 0
    } else {
      message.error(res.data.message || '获取我的应用失败')
    }
  } catch {
    message.error('获取我的应用失败')
  } finally {
    myLoading.value = false
  }
}

const loadGoodApps = async () => {
  goodLoading.value = true
  try {
    const res = await listGoodAppVoByPage({ ...goodQuery })
    if (res.data.code === 0 && res.data.data) {
      goodApps.value = res.data.data.records || []
      await hydrateMissingAppTags(goodApps.value)
      goodTotal.value = Number(res.data.data.totalRow) || 0
    } else {
      message.error(res.data.message || '获取精选应用失败')
    }
  } catch {
    message.error('获取精选应用失败')
  } finally {
    goodLoading.value = false
  }
}

const searchMyApps = () => {
  myQuery.pageNum = 1
  loadMyApps()
}

const searchGoodApps = () => {
  goodQuery.pageNum = 1
  loadGoodApps()
}

const changeMyPage = (page: number) => {
  myQuery.pageNum = page
  loadMyApps()
}

const changeGoodPage = (page: number) => {
  goodQuery.pageNum = page
  loadGoodApps()
}

const openApp = (app: API.AppVO) => {
  router.push({ name: 'appChat', params: { id: app.id }, query: { preview: '1' } })
}

const viewWork = (app: API.AppVO) => {
  const deployUrl = getAppDeployUrl(app)
  if (!deployUrl) {
    message.warning('该应用尚未部署')
    return
  }
  window.open(deployUrl, '_blank', 'noopener,noreferrer')
}

onMounted(() => {
  loadMyApps()
  loadGoodApps()
  loadAvailableTags()
})
</script>

<style scoped>
.home-page {
  min-height: calc(100vh - 64px);
  padding-bottom: 0;
  background: #f6f7fc;
}

.hero {
  position: relative;
  width: 100%;
  min-height: 620px;
  overflow: hidden;
  border: 0;
  background:
    radial-gradient(circle at 14% 18%, rgba(0, 174, 255, 0.3), transparent 30%),
    radial-gradient(circle at 86% 26%, rgba(123, 70, 255, 0.34), transparent 34%),
    linear-gradient(135deg, #050f21 0%, #0a2149 46%, #171a4d 100%);
}

.hero::before {
  position: absolute;
  inset: 0;
  opacity: 0.26;
  background-image:
    linear-gradient(rgba(121, 182, 255, 0.18) 1px, transparent 1px),
    linear-gradient(90deg, rgba(121, 182, 255, 0.18) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.88), transparent 94%);
  content: '';
}

.hero::after {
  position: absolute;
  right: -10%;
  bottom: -160px;
  left: -10%;
  height: 260px;
  opacity: 0.65;
  background: radial-gradient(ellipse at center, rgba(61, 164, 255, 0.32), transparent 68%);
  filter: blur(12px);
  content: '';
}

.hero-content {
  position: relative;
  z-index: 1;
  width: min(1080px, calc(100% - 48px));
  padding: 60px 0 64px;
  margin: 0 auto;
  text-align: center;
}

.hero-glow {
  position: absolute;
  width: 500px;
  height: 500px;
  border-radius: 50%;
  filter: blur(48px);
  opacity: 0.45;
  pointer-events: none;
}

.hero-glow--left {
  top: -220px;
  left: -160px;
  background: #168dff;
}

.hero-glow--right {
  top: 20px;
  right: -200px;
  background: #7548f5;
}

.hero-tag {
  padding: 5px 14px;
  color: #9cdcff;
  border: 1px solid rgba(127, 211, 255, 0.28);
  border-radius: 999px;
  background: rgba(35, 118, 198, 0.18);
  backdrop-filter: blur(12px);
}

.hero h1 {
  max-width: 860px;
  margin: 20px auto 14px;
  color: #f7fbff;
  font-size: clamp(32px, 5vw, 50px);
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: -1px;
  text-shadow: 0 8px 34px rgba(0, 14, 42, 0.55);
}

.hero-subtitle {
  max-width: 700px;
  margin: 0 auto;
  color: #b7c9e8;
  font-size: 16px;
}

.prompt-box {
  padding: 10px;
  margin-top: 32px;
  text-align: left;
  border: 0;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow:
    0 28px 70px rgba(0, 5, 24, 0.45),
    0 0 42px rgba(61, 154, 255, 0.12);
  backdrop-filter: blur(18px);
}

.prompt-input {
  padding: 14px 16px 8px;
  font-size: 15px;
  border: 0;
  outline: 0;
  background: transparent;
  box-shadow: none !important;
}

.prompt-input:focus {
  border: 0;
  outline: 0;
  box-shadow: none !important;
}

.prompt-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 4px 6px 4px;
}

.prompt-footer :deep(.ant-btn) {
  min-width: 126px;
  border-radius: 12px;
  background: linear-gradient(135deg, #1677ff, #6448e8);
  box-shadow: 0 8px 20px rgba(42, 100, 238, 0.3);
}

.quick-prompts {
  margin-top: 28px;
}

.quick-heading {
  margin-bottom: 12px;
  color: rgba(210, 225, 250, 0.72);
  font-size: 13px;
  letter-spacing: 0.04em;
  text-align: left;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.quick-prompt-card {
  display: flex;
  align-items: flex-start;
  min-width: 0;
  gap: 12px;
  padding: 14px 16px;
  color: inherit;
  text-align: left;
  border: 1px solid rgba(143, 190, 255, 0.18);
  border-radius: 15px;
  background: rgba(7, 24, 55, 0.52);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.04);
  cursor: pointer;
  backdrop-filter: blur(14px);
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    background-color 0.2s ease;
}

.quick-prompt-card:hover,
.quick-prompt-card:focus-visible {
  border-color: rgba(103, 208, 255, 0.58);
  outline: 0;
  background: rgba(18, 50, 94, 0.72);
  transform: translateY(-2px);
}

.quick-index {
  flex: none;
  color: #67d4ff;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.quick-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 4px;
}

.quick-copy strong {
  color: #f1f7ff;
  font-size: 14px;
  font-weight: 600;
}

.quick-copy > span {
  display: -webkit-box;
  overflow: hidden;
  color: #aebfe0;
  font-size: 12px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.app-section {
  width: 100%;
  padding: 48px max(24px, calc((100% - 1280px) / 2));
  margin: 0;
  border-top: 0;
  background:
    radial-gradient(circle at 8% 0, rgba(45, 148, 255, 0.16), transparent 30%),
    radial-gradient(circle at 94% 8%, rgba(98, 193, 255, 0.1), transparent 24%),
    linear-gradient(180deg, #edf5ff 0%, #f8faff 100%);
  box-shadow: inset 0 28px 48px -38px rgba(7, 22, 50, 0.55);
}

.featured-section {
  padding-top: 56px;
  padding-bottom: 64px;
  background:
    radial-gradient(circle at 92% 0, rgba(120, 86, 255, 0.17), transparent 30%),
    radial-gradient(circle at 6% 18%, rgba(76, 157, 255, 0.11), transparent 26%),
    linear-gradient(180deg, #f0efff 0%, #f8f7ff 100%);
  box-shadow: none;
}

.app-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.section-empty {
  padding: 48px 0;
  border: 1px dashed #d8deea;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.65);
}

.login-empty {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 28px;
  border: 1px dashed #cfd9e8;
  border-radius: 16px;
  background: #fff;
}

.login-empty > div:nth-child(2) {
  flex: 1;
}

.login-empty h3 {
  margin: 0 0 4px;
  color: #1d2939;
  font-size: 17px;
}

.login-empty p {
  margin: 0;
  color: #667085;
}

.empty-symbol {
  display: grid;
  width: 52px;
  height: 52px;
  place-items: center;
  color: #fff;
  font-weight: 700;
  border-radius: 15px;
  background: linear-gradient(145deg, #1677ff, #7651df);
}

.pagination-row {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

@media (max-width: 1100px) {
  .app-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 820px) {
  .quick-grid {
    grid-template-columns: 1fr;
  }

  .app-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 560px) {
  .hero-content {
    width: min(100% - 32px, 1080px);
    padding: 42px 0 48px;
  }

  .app-grid {
    grid-template-columns: 1fr;
  }

  .app-section {
    padding-right: 16px;
    padding-left: 16px;
  }

  .prompt-footer :deep(.ant-btn) {
    width: 100%;
  }

  .quick-copy > span {
    -webkit-line-clamp: 3;
  }

  .login-empty {
    align-items: flex-start;
    flex-wrap: wrap;
  }
}
</style>
