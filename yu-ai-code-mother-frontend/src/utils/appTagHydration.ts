import { getAppVoById } from '@/api/appController'

/**
 * 兼容列表接口暂未返回 tags 的情况：只对缺失标签的应用补查详情。
 */
export async function hydrateMissingAppTags(apps: API.AppVO[]): Promise<void> {
  const queue = apps.filter((app) => app.id && (app.tags === undefined || app.tags === null))
  if (!queue.length) {
    return
  }

  const workerCount = Math.min(5, queue.length)
  const workers = Array.from({ length: workerCount }, async () => {
    while (queue.length) {
      const app = queue.shift()
      if (!app?.id) {
        continue
      }
      try {
        const response = await getAppVoById({ id: app.id })
        if (response.data.code === 0 && response.data.data?.tags !== undefined) {
          app.tags = response.data.data.tags
        }
      } catch {
        // 单个应用标签补查失败时保持原卡片展示，不阻塞整个列表
      }
    }
  })
  await Promise.all(workers)
}
