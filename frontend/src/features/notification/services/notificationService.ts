import { apiClient } from '../../../services/apiClient'
import type { Notification } from '../../../types/models'

/** Notifications of the authenticated user, newest first. */
export function getMyNotifications(): Promise<Notification[]> {
  return apiClient.get<Notification[]>('/notifications/me')
}

export function markAsRead(id: number): Promise<Notification> {
  return apiClient.patch<Notification>(`/notifications/${id}/read`)
}
