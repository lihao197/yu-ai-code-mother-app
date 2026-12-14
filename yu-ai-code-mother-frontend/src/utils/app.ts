import { API_BASE_URL } from '@/request'

export const GOOD_APP_PRIORITY = 99

export function getAppPreviewUrl(app?: API.AppVO): string {
  if (!app?.id || !app.codeGenType) {
    return ''
  }
  return `${API_BASE_URL}/static/${encodeURIComponent(`${app.codeGenType}_${app.id}`)}/`
}

export function resolveDeployUrl(value: unknown): string {
  if (typeof value === 'string') {
    return value
  }
  if (value && typeof value === 'object') {
    const data = value as Record<string, unknown>
    for (const key of ['url', 'deployUrl', 'data']) {
      if (typeof data[key] === 'string') {
        return data[key]
      }
    }
  }
  return ''
}

export function getAppDisplayName(app?: API.AppVO): string {
  return app?.appName || app?.initPrompt?.slice(0, 12) || '未命名应用'
}

export function getAppInitial(app?: API.AppVO): string {
  return getAppDisplayName(app).slice(0, 1).toUpperCase()
}
