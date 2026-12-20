const API_BASE = import.meta.env.VITE_API_BASE || './api'

export async function apiRequest(path) {
  const response = await fetch(`${API_BASE}/${path}`)
  const data = await response.json().catch(() => null)

  if (!response.ok) {
    throw new Error(data?.error?.message || 'Ошибка запроса')
  }

  return data
}

export function normalizeTag(raw) {
  return (raw || '').trim().toUpperCase().replace(/^#/, '')
}

export function formatDateTime(time) {
  return new Date(time).toLocaleString('ru-RU', {
    day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit'
  })
}
