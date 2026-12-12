import { useState } from 'react'
import { Link } from 'react-router-dom'

import { useAuth } from '../../auth/hooks/useAuth'
import { useFetch } from '../../../hooks/useFetch'
import { getStats, getUsers, setUserEnabled, getOrders } from '../services/adminService'
import { Spinner } from '../../../components/common/Spinner'
import { ErrorMessage } from '../../../components/common/ErrorMessage'
import { EmptyState } from '../../../components/common/EmptyState'
import { OrderStatusBadge } from '../../order/components/OrderStatusBadge'
import { formatCurrency, formatDateTime } from '../../../utils/format'
import type { User } from '../types'

function AdminDashboardPage() {
  const { isAuthenticated, isAdmin } = useAuth()
  const stats = useFetch(getStats)
  const users = useFetch(getUsers)
  const [rowError, setRowError] = useState('')

  if (!isAuthenticated) {
    return (
      <div className="page">
        <EmptyState
          title="Admins only"
          message="Log in with an administrator account to open the dashboard."
          actionLabel="Login"
          actionTo="/login"
        />
      </div>
    )
  }

  if (!isAdmin) {
    return (
      <div className="page">
        <EmptyState
          title="Access denied"
          message="This dashboard is only available to administrator accounts."
          actionLabel="Back to restaurants"
          actionTo="/"
        />
      </div>
    )
  }

  const toggleUser = async (user: User) => {
    setRowError('')
    try {
      await setUserEnabled(user.id, !user.enabled)
      users.reload?.()
    } catch (err) {
      setRowError(err instanceof Error ? err.message : 'Could not update the user.')
    }
  }

  return (
    <div className="page">
      <h1>Admin Dashboard</h1>

      {stats.loading && <Spinner label="Loading statistics…" />}
      {stats.error && <ErrorMessage message={stats.error} onRetry={stats.reload} />}

      {stats.data && (
        <div className="stats-grid">
          <div className="stat-card">
            <span className="stat-value">{stats.data.users}</span>
            <span className="stat-label">Users</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{stats.data.restaurants}</span>
            <span className="stat-label">Restaurants</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{stats.data.foodItems}</span>
            <span className="stat-label">Menu items</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{stats.data.orders}</span>
            <span className="stat-label">Orders</span>
          </div>
          <div className="stat-card">
            <span className="stat-value">{formatCurrency(stats.data.grossRevenue)}</span>
            <span className="stat-label">Gross revenue</span>
          </div>
        </div>
      )}

      <h2 className="section-title">Users</h2>
      {users.loading && <Spinner label="Loading users…" />}
      {users.error && <ErrorMessage message={users.error} onRetry={users.reload} />}
      {rowError && (
        <p className="form-error" role="alert">
          {rowError}
        </p>
      )}
      {users.data && (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Joined</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {users.data.map((user) => (
                <tr key={user.id}>
                  <td>{user.name}</td>
                  <td>{user.email}</td>
                  <td>{user.role}</td>
                  <td>{formatDateTime(user.createdAt)}</td>
                  <td>
                    {user.enabled ? (
                      <span className="badge badge-open">Active</span>
                    ) : (
                      <span className="badge badge-closed">Disabled</span>
                    )}
                  </td>
                  <td>
                    <button type="button" className="btn btn-secondary" onClick={() => void toggleUser(user)}>
                      {user.enabled ? 'Disable' : 'Enable'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <h2 className="section-title">Recent orders</h2>
      <RecentOrders />
    </div>
  )
}

function RecentOrders() {
  const { data: orders, loading, error } = useFetch(getOrders)

  if (loading) return <Spinner label="Loading orders…" />
  if (error) return <ErrorMessage message={error} />
  if (!orders || orders.length === 0) return <p>No orders placed yet.</p>

  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead>
          <tr>
            <th>Order</th>
            <th>Customer</th>
            <th>Placed</th>
            <th>Status</th>
            <th>Total</th>
          </tr>
        </thead>
        <tbody>
          {orders.slice(0, 20).map((order) => (
            <tr key={order.id}>
              <td>
                <Link to={`/orders/${order.id}`}>#{order.id}</Link>
              </td>
              <td>{order.customerId}</td>
              <td>{formatDateTime(order.createdAt)}</td>
              <td>
                <OrderStatusBadge status={order.status} />
              </td>
              <td>{formatCurrency(order.totalAmount)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default AdminDashboardPage
