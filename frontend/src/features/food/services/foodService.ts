import { apiClient } from '../../../services/apiClient'
import type { FoodItem } from '../../../types/models'

/** Menu items of a restaurant (available items only). */
export function getFoodItems(restaurantId: number | string): Promise<FoodItem[]> {
  return apiClient.get<FoodItem[]>(`/restaurants/${restaurantId}/food-items`)
}

export function foodImageUrl(imageUrl: string | null): string | null {
  return imageUrl ? `/uploads/${imageUrl}` : null
}
