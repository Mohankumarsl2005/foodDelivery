import { Link } from 'react-router-dom'

import { OrderStatusBadge } from './OrderStatusBadge'
import { formatCurrency, formatDateTime } from '../../../utils/format'
import type { Order } from '../../../types/models'

export function OrderCard({ order }: { order: Order }) {
  return (
    <Link to={`/orders/${order.id}`} className="order-card">
      <div className="order-card-head">
        <strong>Order #{order.id}</strong>
        <OrderStatusBadge status={order.status} />
      </div>
      <p className="order-meta">{formatDateTime(order.createdAt)}</p>
      <ul className="order-items">
        {order.items.map((item) => (
          <li key={item.foodItemId}>
            {item.quantity} × {item.foodItemName}
          </li>
        ))}
      </ul>
      <p className="order-total">{formatCurrency(order.totalAmount)}</p>
    </Link>
  )
}
