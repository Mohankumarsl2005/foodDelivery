import { Link, useParams } from 'react-router-dom'

import { useFetch } from '../../../hooks/useFetch'
import { getOrder } from '../services/orderService'
import { PaymentMethods } from '../../payment/components/PaymentMethods'
import { OrderStatusBadge } from '../components/OrderStatusBadge'
import { Spinner } from '../../../components/common/Spinner'
import { ErrorMessage } from '../../../components/common/ErrorMessage'
import { formatCurrency, formatDateTime } from '../../../utils/format'

function OrderConfirmationPage() {
  const { id } = useParams<{ id: string }>()

  const { data: order, loading, error, reload } = useFetch(
    () => (id ? getOrder(id) : Promise.reject(new Error('Order not found'))),
    [id],
  )

  if (loading) return <Spinner label="Loading order…" />
  if (error) {
    return (
      <div className="page">
        <ErrorMessage message={error} onRetry={reload} />
        <p>
          <Link to="/orders">Back to my orders</Link>
        </p>
      </div>
    )
  }
  if (!order) {
    return (
      <div className="page">
        <h2>Order not found</h2>
        <Link to="/orders">Back to my orders</Link>
      </div>
    )
  }

  const paid = order.status !== 'PLACED'

  return (
    <div className="page">
      <div className="confirmation-head">
        <h1>Order #{order.id}</h1>
        <OrderStatusBadge status={order.status} />
      </div>
      <p className="order-meta">Placed {formatDateTime(order.createdAt)}</p>

      <section className="order-details">
        <h2>Items</h2>
        <ul className="order-items-detail">
          {order.items.map((item) => (
            <li key={item.foodItemId}>
              <span>
                {item.quantity} × {item.foodItemName}
              </span>
              <span>{formatCurrency(item.subtotal)}</span>
            </li>
          ))}
        </ul>
        <div className="summary-row total">
          <span>Total</span>
          <span>{formatCurrency(order.totalAmount)}</span>
        </div>
      </section>

      <PaymentMethods orderId={order.id} paid={paid} onPaid={reload} />
    </div>
  )
}

export default OrderConfirmationPage
