import { CartItemList } from '../components/CartItemList'
import { CartSummary } from '../components/CartSummary'

function CartPage() {
  return (
    <div className="page cart-page">
      <h1>Your Cart</h1>
      <div className="cart-layout">
        <CartItemList />
        <CartSummary />
      </div>
    </div>
  )
}

export default CartPage
