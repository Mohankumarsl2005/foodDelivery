export type UserRole = 'CUSTOMER' | 'RESTAURANT_OWNER' | 'DELIVERY_PARTNER' | 'ADMIN'

export type User = {
  id: number
  name: string
  email: string
  phoneNumber: string | null
  role: UserRole
  enabled: boolean
  createdAt: string
  updatedAt: string | null
}

export type Restaurant = {
  id: number
  name: string
  description: string | null
  address: string | null
  phoneNumber: string | null
  cuisineType: string | null
  open: boolean
  createdAt: string
}

export type FoodItem = {
  id: number
  restaurantId: number
  name: string
  description: string | null
  price: number
  available: boolean
  imageUrl: string | null
  createdAt: string
}

export type CartItem = {
  foodItemId: number
  name: string
  unitPrice: number
  quantity: number
  subtotal: number
}

export type Cart = {
  restaurantId: number | null
  items: CartItem[]
  totalItems: number
  total: number
}

export type OrderItem = {
  foodItemId: number
  foodItemName: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export type OrderStatus =
  | 'PLACED'
  | 'CONFIRMED'
  | 'PREPARING'
  | 'OUT_FOR_DELIVERY'
  | 'DELIVERED'
  | 'CANCELLED'

export type Order = {
  id: number
  customerId: number
  totalAmount: number
  status: OrderStatus
  createdAt: string
  items: OrderItem[]
}

export type PaymentMethod = 'CASH_ON_DELIVERY' | 'UPI' | 'CARD' | 'NET_BANKING'

export type PaymentStatus = 'PENDING' | 'SUCCESS' | 'FAILED' | 'REFUNDED'

export type Payment = {
  id: number
  order: { id: number }
  amount: number
  paymentMethod: PaymentMethod
  status: PaymentStatus
  transactionId: string | null
  createdAt: string | null
}

export type Notification = {
  id: number
  userId: number
  message: string
  read: boolean
  createdAt: string
}

export type AdminStats = {
  users: number
  restaurants: number
  foodItems: number
  orders: number
  grossRevenue: number
  generatedAt: string
}
