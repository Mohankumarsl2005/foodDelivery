import { useFetch } from '../../../hooks/useFetch'
import { getFoodItems } from '../services/foodService'
import { FoodItemCard } from './FoodItemCard'
import { Spinner } from '../../../components/common/Spinner'
import { ErrorMessage } from '../../../components/common/ErrorMessage'
import { EmptyState } from '../../../components/common/EmptyState'

export function FoodItemList({ restaurantId }: { restaurantId: number }) {
  const { data: items, loading, error, reload } = useFetch(
    () => getFoodItems(restaurantId),
    [restaurantId],
  )

  if (loading) return <Spinner label="Loading menu…" />
  if (error) return <ErrorMessage message={error} onRetry={reload} />
  if (!items || items.length === 0) {
    return <EmptyState title="No menu yet" message="This restaurant has not published any items." />
  }

  return (
    <div className="food-grid">
      {items.map((item) => (
        <FoodItemCard key={item.id} item={item} />
      ))}
    </div>
  )
}
