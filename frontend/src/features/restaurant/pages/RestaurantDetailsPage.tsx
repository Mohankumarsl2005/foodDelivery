import { Link, useParams } from 'react-router-dom'

import { useFetch } from '../../../hooks/useFetch'
import { getRestaurantById } from '../services/restaurantService'
import { FoodItemList } from '../../food/components/FoodItemList'
import { Spinner } from '../../../components/common/Spinner'
import { ErrorMessage } from '../../../components/common/ErrorMessage'

function RestaurantDetailsPage() {
  const { id } = useParams<{ id: string }>()

  const {
    data: restaurant,
    loading,
    error,
    reload,
  } = useFetch(
    () => (id ? getRestaurantById(id) : Promise.reject(new Error('Restaurant not found'))),
    [id],
  )

  if (loading) return <Spinner label="Loading restaurant…" />
  if (error) {
    return (
      <div className="page">
        <ErrorMessage message={error} onRetry={reload} />
        <p>
          <Link to="/">Back to restaurants</Link>
        </p>
      </div>
    )
  }

  if (!restaurant) {
    return (
      <div className="page">
        <h2>Restaurant not found</h2>
        <Link to="/">Back to restaurants</Link>
      </div>
    )
  }

  return (
    <div className="page">
      <header className="details-header">
        <div>
          <h1>{restaurant.name}</h1>
          <p>{restaurant.description ?? 'Great food, fast delivery.'}</p>
          <p className="restaurant-address">{restaurant.address}</p>
          <span className={restaurant.open ? 'badge badge-open' : 'badge badge-closed'}>
            {restaurant.open ? 'Open now' : 'Currently closed'}
          </span>
        </div>
      </header>

      <h2 className="section-title">Menu</h2>
      <FoodItemList restaurantId={restaurant.id} />
    </div>
  )
}

export default RestaurantDetailsPage
