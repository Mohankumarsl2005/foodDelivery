import { ApiError, toApiError } from './apiError'
import { getToken, removeToken } from '../utils/storage'

type ApiConfig = {
  headers?: Record<string, string>
  params?: Record<string, string | number | boolean | undefined>
}

const baseURL = (import.meta.env.VITE_API_URL as string | undefined) ?? '/api'

function buildUrl(url: string, params?: ApiConfig['params']): string {
  const path = `${baseURL}${url.startsWith('/') ? url : `/${url}`}`
  if (!params) return path

  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined) search.set(key, String(value))
  })
  const query = search.toString()
  return query ? `${path}?${query}` : path
}

async function request<T>(
  method: string,
  url: string,
  data?: unknown,
  config: ApiConfig = {},
): Promise<T> {
  const headers: Record<string, string> = {
    Accept: 'application/json',
    ...config.headers,
  }

  const token = getToken()
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(buildUrl(url, config.params), {
    method,
    headers,
    body: data === undefined ? undefined : JSON.stringify(data),
  })

  if (response.status === 401) {
    // expired/invalid token: reset the session so the UI shows the logged-out state
    removeToken()
  }

  if (!response.ok) {
    let body: unknown = null
    try {
      body = await response.json()
    } catch {
      // non-JSON error body
    }
    throw toApiError(response.status, body)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return (await response.json()) as T
}

/** Minimal typed HTTP client around fetch with JWT and JSON handling. */
export const apiClient = {
  get<T>(url: string, config?: ApiConfig) {
    return request<T>('GET', url, undefined, config)
  },
  post<T>(url: string, data?: unknown, config?: ApiConfig) {
    return request<T>('POST', url, data, config)
  },
  put<T>(url: string, data?: unknown, config?: ApiConfig) {
    return request<T>('PUT', url, data, config)
  },
  patch<T>(url: string, data?: unknown, config?: ApiConfig) {
    return request<T>('PATCH', url, data, config)
  },
  delete<T>(url: string, config?: ApiConfig) {
    return request<T>('DELETE', url, undefined, config)
  },
}

export type { ApiError }
