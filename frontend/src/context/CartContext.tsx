import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'

import { useAuth } from './AuthContext'
import { apiClient } from '../services/apiClient'
import type { Cart, Order } from '../types/models'

type CartContextValue = {
  cart: Cart
  busy: boolean
  addItem: (foodItemId: number, quantity?: number) => Promise<void>
  updateItem: (foodItemId: number, quantity: number) => Promise<void>
  removeItem: (foodItemId: number) => Promise<void>
  clear: () => Promise<void>
  checkout: () => Promise<Order>
  refresh: () => Promise<void>
}

const EMPTY_CART: Cart = { restaurantId: null, items: [], totalItems: 0, total: 0 }

const CartContext = createContext<CartContextValue | null>(null)

export function CartProvider({ children }: { children: ReactNode }) {
  const { isAuthenticated } = useAuth()
  const [cart, setCart] = useState<Cart>(EMPTY_CART)
  const [busy, setBusy] = useState(false)

  const refresh = useCallback(async () => {
    if (!isAuthenticated) {
      setCart(EMPTY_CART)
      return
    }
    setBusy(true)
    try {
      setCart(await apiClient.get<Cart>('/cart'))
    } catch {
      // backend unreachable or not a customer account: keep local state
    } finally {
      setBusy(false)
    }
  }, [isAuthenticated])

  useEffect(() => {
    void refresh()
  }, [refresh])

  const mutate = useCallback(
    async (action: () => Promise<Cart>) => {
      setBusy(true)
      try {
        setCart(await action())
      } finally {
        setBusy(false)
      }
    },
    [],
  )

  const addItem = useCallback(
    (foodItemId: number, quantity = 1) => mutate(() => apiClient.post<Cart>('/cart/items', { foodItemId, quantity })),
    [mutate],
  )

  const updateItem = useCallback(
    (foodItemId: number, quantity: number) =>
      mutate(() => apiClient.put<Cart>(`/cart/items/${foodItemId}`, { quantity })),
    [mutate],
  )

  const removeItem = useCallback(
    (foodItemId: number) => mutate(() => apiClient.delete<Cart>(`/cart/items/${foodItemId}`)),
    [mutate],
  )

  const clear = useCallback(async () => {
    await mutate(async () => {
      await apiClient.delete('/cart')
      return EMPTY_CART
    })
  }, [mutate])

  const checkout = useCallback(async () => {
    setBusy(true)
    try {
      const order = await apiClient.post<Order>('/cart/checkout')
      setCart(EMPTY_CART)
      return order
    } finally {
      setBusy(false)
    }
  }, [])

  const value = useMemo<CartContextValue>(
    () => ({ cart, busy, addItem, updateItem, removeItem, clear, checkout, refresh }),
    [cart, busy, addItem, updateItem, removeItem, clear, checkout, refresh],
  )

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart(): CartContextValue {
  const context = useContext(CartContext)
  if (!context) {
    throw new Error('useCart must be used inside CartProvider')
  }
  return context
}
