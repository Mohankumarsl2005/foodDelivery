import { Route, Routes } from 'react-router-dom'

import RestaurantListPage from '../features/restaurant/pages/RestaurantListPage'
import RestaurantDetailsPage from '../features/restaurant/pages/RestaurantDetailsPage'
import CartPage from '../features/cart/pages/CartPage'
import LoginPage from '../features/auth/pages/LoginPage'
import RegisterPage from '../features/auth/pages/RegisterPage'
import OrdersPage from '../features/order/pages/OrdersPage'
import OrderConfirmationPage from '../features/order/pages/OrderConfirmationPage'
import AdminDashboardPage from '../features/admin/pages/AdminDashboardPage'
import { NotFoundPage } from '../components/common/NotFoundPage'

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<RestaurantListPage />} />
      <Route path="/restaurants/:id" element={<RestaurantDetailsPage />} />
      <Route path="/cart" element={<CartPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/orders" element={<OrdersPage />} />
      <Route path="/orders/:id" element={<OrderConfirmationPage />} />
      <Route path="/admin" element={<AdminDashboardPage />} />
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}

export default AppRoutes
