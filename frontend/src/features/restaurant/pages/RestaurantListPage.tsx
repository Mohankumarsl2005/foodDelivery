import { useMemo, useState } from 'react'

import { useFetch } from '../../../hooks/useFetch'
import { useDebounce } from '../../../hooks/useDebounce'
import { getRestaurants } from '../services/restaurantService'
import { RestaurantCard } from '../components/RestaurantCard'
import { Spinner } from '../../../components/common/Spinner'
import { ErrorMessage } from '../../../components/common/ErrorMessage'
import { EmptyState } from '../../../components/common/EmptyState'

function RestaurantListPage() {
  const [search, setSearch] = useState('')
  const debouncedSearch = useDebounce(search, 250)
  const { data: restaurants, loading, error, reload } = useFetch(getRestaurants)

  const filtered = useMemo(() => {
    const list = restaurants ?? []
    const query = debouncedSearch.trim().toLowerCase()
    if (!query) return list
    return list.filter(
      (restaurant) =>
        restaurant.name.toLowerCase().includes(query) ||
        (restaurant.cuisineType ?? '').toLowerCase().includes(query),
    )
  }, [restaurants, debouncedSearch])

  return (
    <div className="page">
      <section className="hero">
        <h1>Delicious food, delivered to your door.</h1>
        <p>Discover the best restaurants around you with FoodExpress.</p>
        <input
          type="search"
          className="search-input"
          placeholder="Search restaurants or cuisines…"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
          aria-label="Search restaurants"
        />
      </section>

      {loading && <Spinner label="Loading restaurants…" />}
      {error && <ErrorMessage message={error} onRetry={reload} />}

      {!loading && !error && filtered.length === 0 && (
        <EmptyState
          title="No restaurants found"
          message="Try a different search, or check back soon — new restaurants join every week."
        />
      )}

      <section className="restaurant-grid">
        {filtered.map((restaurant) => (
          <RestaurantCard key={restaurant.id} restaurant={restaurant} />
        ))}
      </section>
    </div>
  )
}

export default RestaurantListPage
