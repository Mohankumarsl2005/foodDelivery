import { apiClient } from '../../../services/apiClient'
import type { Order } from '../../../types/models'

/** Orders of the authenticated customer, newest first. */
export function getMyOrders(): Promise<Order[]> {
  return apiClient.get<Order[]>('/orders')
}

export function getOrder(orderId: number | string): Promise<Order> {
  return apiClient.get<Order>(`/orders/${orderId}`)
}
