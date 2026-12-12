import { apiClient } from '../../../services/apiClient'
import type { AdminStats, Order, User } from '../../../types/models'

export function getStats(): Promise<AdminStats> {
  return apiClient.get<AdminStats>('/admin/stats')
}

export function getUsers(): Promise<User[]> {
  return apiClient.get<User[]>('/admin/users')
}

export function setUserEnabled(id: number, enabled: boolean): Promise<User> {
  return apiClient.patch<User>(`/admin/users/${id}/enabled`, undefined, {
    params: { enabled },
  })
}

export function getOrders(): Promise<Order[]> {
  return apiClient.get<Order[]>('/admin/orders')
}
