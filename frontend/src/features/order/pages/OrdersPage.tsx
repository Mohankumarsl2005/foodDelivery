import { Link } from 'react-router-dom'

import { useAuth } from '../../auth/hooks/useAuth'
import { useFetch } from '../../../hooks/useFetch'
import { getMyOrders } from '../services/orderService'
import { OrderCard } from '../components/OrderCard'
import { Spinner } from '../../../components/common/Spinner'
import { ErrorMessage } from '../../../components/common/ErrorMessage'
import { EmptyState } from '../../../components/common/EmptyState'

function OrdersPage() {
  const { isAuthenticated } = useAuth()

  if (!isAuthenticated) {
    return (
      <div className="page">
        <EmptyState
          title="Login required"
          message="Log in to see the orders you have placed."
          actionLabel="Login"
          actionTo="/login"
        />
      </div>
    )
  }

  const { data: orders, loading, error, reload } = useFetch(getMyOrders)

  return (
    <div className="page">
      <h1>My Orders</h1>
      {loading && <Spinner label="Loading orders…" />}
      {error && <ErrorMessage message={error} onRetry={reload} />}
      {!loading && !error && orders && orders.length === 0 && (
        <EmptyState
          title="No orders yet"
          message="Your order history will appear here after your first checkout."
          actionLabel="Browse restaurants"
          actionTo="/"
        />
      )}
      <div className="order-grid">
        {(orders ?? []).map((order) => (
          <OrderCard key={order.id} order={order} />
        ))}
      </div>
      {orders && orders.length > 0 && (
        <p className="muted-link">
          Need another restaurant? <Link to="/">Browse restaurants</Link>
        </p>
      )}
    </div>
  )
}

export default OrdersPage
