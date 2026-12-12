import { apiClient } from '../../../services/apiClient'
import type { Restaurant } from '../../../types/models'

/** Public list of restaurants; open state included. */
export function getRestaurants(): Promise<Restaurant[]> {
  return apiClient.get<Restaurant[]>('/restaurants')
}

export function getRestaurantById(id: number | string): Promise<Restaurant> {
  return apiClient.get<Restaurant>(`/restaurants/${id}`)
}

export function searchRestaurants(params: {
  name?: string
  cuisineType?: string
}): Promise<Restaurant[]> {
  return apiClient.get<Restaurant[]>('/restaurants', { params })
}
