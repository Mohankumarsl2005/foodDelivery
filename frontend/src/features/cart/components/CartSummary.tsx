import { useNavigate } from 'react-router-dom'
import { useState } from 'react'

import { useCart } from '../../../context/CartContext'
import { useAuth } from '../../auth/hooks/useAuth'
import { formatCurrency } from '../../../utils/format'
import { Button } from '../../../components/ui/Button'

export function CartSummary() {
  const { cart, checkout, busy } = useCart()
  const { isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')

  if (!isAuthenticated) {
    return (
      <aside className="cart-summary">
        <h2>Summary</h2>
        <p>Log in as a customer to place your order.</p>
        <Button onClick={() => navigate('/login')}>Login</Button>
      </aside>
    )
  }

  const handleCheckout = async () => {
    setError('')
    try {
      const order = await checkout()
      navigate(`/orders/${order.id}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Checkout failed.')
    }
  }

  return (
    <aside className="cart-summary">
      <h2>Summary</h2>
      <div className="summary-row">
        <span>Items</span>
        <span>{cart.totalItems}</span>
      </div>
      <div className="summary-row total">
        <span>Total</span>
        <span>{formatCurrency(cart.total)}</span>
      </div>
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
      <Button onClick={handleCheckout} disabled={busy || cart.items.length === 0}>
        {busy ? 'Placing order…' : 'Proceed to Checkout'}
      </Button>
    </aside>
  )
}
