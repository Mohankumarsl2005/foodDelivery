import { apiClient } from '../../../services/apiClient'
import type { Cart } from '../../../types/models'

export function getCart(): Promise<Cart> {
  return apiClient.get<Cart>('/cart')
}

export function addCartItem(foodItemId: number, quantity: number): Promise<Cart> {
  return apiClient.post<Cart>('/cart/items', { foodItemId, quantity })
}

export function updateCartItem(foodItemId: number, quantity: number): Promise<Cart> {
  return apiClient.put<Cart>(`/cart/items/${foodItemId}`, { quantity })
}

export function removeCartItem(foodItemId: number): Promise<Cart> {
  return apiClient.delete<Cart>(`/cart/items/${foodItemId}`)
}

export function clearCart(): Promise<void> {
  return apiClient.delete('/cart')
}
