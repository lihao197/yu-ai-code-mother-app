import { API_BASE_URL } from '@/request'

export const GOOD_APP_PRIORITY = 99

const DEPLOY_BASE_URL = (import.meta.env.VITE_DEPLOY_BASE_URL || 'http://localhost').replace(
  /\/$/,
  '',
)

export function getAppPreviewUrl(app?: API.AppVO): string {
  if (!app?.id) {
    return ''
  }
  return `${API_BASE_URL}/static/${encodeURIComponent(app.id)}/`
}

export function getAppDeployUrl(app?: API.AppVO): string {
  const deployKey = app?.deployKey?.trim()
  if (!deployKey) {
    return ''
  }
  return `${DEPLOY_BASE_URL}/${encodeURIComponent(deployKey)}`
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
