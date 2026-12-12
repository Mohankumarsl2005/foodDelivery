import { useState } from 'react'
import { Link } from 'react-router-dom'

import { useAuth } from '../../auth/hooks/useAuth'
import { useCart } from '../../../context/CartContext'
import { foodImageUrl } from '../services/foodService'
import { formatCurrency } from '../../../utils/format'
import type { FoodItem } from '../../../types/models'

type FoodItemCardProps = {
  item: FoodItem
}

export function FoodItemCard({ item }: FoodItemCardProps) {
  const { isCustomer, isAuthenticated } = useAuth()
  const { addItem } = useCart()
  const [adding, setAdding] = useState(false)
  const [error, setError] = useState('')
  const image = foodImageUrl(item.imageUrl)

  const handleAdd = async () => {
    setAdding(true)
    setError('')
    try {
      await addItem(item.id, 1)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not add the item.')
    } finally {
      setAdding(false)
    }
  }

  return (
    <article className="food-card">
      {image ? (
        <img src={image} alt={item.name} loading="lazy" />
      ) : (
        <div className="food-thumb" aria-hidden="true">
          🍜
        </div>
      )}
      <div className="food-card-body">
        <h3>{item.name}</h3>
        {item.description && <p>{item.description}</p>}
        <div className="food-card-footer">
          <span className="food-price">{formatCurrency(item.price)}</span>
          {isCustomer && item.available && (
            <button type="button" className="btn btn-primary" onClick={handleAdd} disabled={adding}>
              {adding ? 'Adding…' : 'Add to cart'}
            </button>
          )}
          {!isAuthenticated && (
            <Link to="/login" className="btn btn-secondary">
              Login to order
            </Link>
          )}
          {isCustomer && !item.available && <span className="badge badge-closed">Unavailable</span>}
        </div>
        {error && (
          <p className="form-error" role="alert">
            {error}
          </p>
        )}
      </div>
    </article>
  )
}
