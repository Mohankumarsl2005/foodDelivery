import { Link } from 'react-router-dom'

import type { Restaurant } from '../../../types/models'

type RestaurantCardProps = {
  restaurant: Restaurant
}

export function RestaurantCard({ restaurant }: RestaurantCardProps) {
  return (
    <Link to={`/restaurants/${restaurant.id}`} className="restaurant-card">
      <div className="restaurant-thumb" aria-hidden="true">
        {restaurant.name.slice(0, 1)}
      </div>
      <div className="restaurant-card-body">
        <h3>{restaurant.name}</h3>
        <p className="restaurant-cuisine">{restaurant.cuisineType ?? 'Multicuisine'}</p>
        <p className="restaurant-address">{restaurant.address}</p>
        <span className={restaurant.open ? 'badge badge-open' : 'badge badge-closed'}>
          {restaurant.open ? 'Open now' : 'Closed'}
        </span>
      </div>
    </Link>
  )
}
