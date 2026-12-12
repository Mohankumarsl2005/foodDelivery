import { useState } from 'react'
import { Link } from 'react-router-dom'

import { useCart } from '../../../context/CartContext'
import { formatCurrency } from '../../../utils/format'

export function CartItemList() {
  const { cart, updateItem, removeItem, busy } = useCart()
  const [error, setError] = useState('')

  const run = async (action: () => Promise<void>) => {
    setError('')
    try {
      await action()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Cart update failed.')
    }
  }

  if (cart.items.length === 0) {
    return (
      <div className="empty-state">
        <h2>Your cart is empty</h2>
        <p>Browse restaurants and add something delicious.</p>
        <Link to="/" className="btn btn-primary">
          Explore restaurants
        </Link>
      </div>
    )
  }

  return (
    <div className="cart-list">
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}

      {cart.items.map((item) => (
        <div className="cart-row" key={item.foodItemId}>
          <div className="cart-row-info">
            <h3>{item.name}</h3>
            <p>{formatCurrency(item.unitPrice)} each</p>
          </div>

          <div className="quantity-controls">
            <button
              type="button"
              aria-label={`Decrease ${item.name}`}
              disabled={busy}
              onClick={() => run(() => updateItem(item.foodItemId, item.quantity - 1))}
            >
              −
            </button>
            <span>{item.quantity}</span>
            <button
              type="button"
              aria-label={`Increase ${item.name}`}
              disabled={busy}
              onClick={() => run(() => updateItem(item.foodItemId, item.quantity + 1))}
            >
              +
            </button>
          </div>

          <span className="cart-row-subtotal">{formatCurrency(item.subtotal)}</span>

          <button
            type="button"
            className="cart-remove"
            aria-label={`Remove ${item.name}`}
            disabled={busy}
            onClick={() => run(() => removeItem(item.foodItemId))}
          >
            ✕
          </button>
        </div>
      ))}
    </div>
  )
}
