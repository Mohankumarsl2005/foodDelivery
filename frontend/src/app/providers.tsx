import type { ReactNode } from 'react'

import { AuthProvider } from '../context/AuthContext'
import { CartProvider } from '../context/CartContext'

/** Composes every global context provider in one place. */
export function AppProviders({ children }: { children: ReactNode }) {
  return (
    <AuthProvider>
      <CartProvider>{children}</CartProvider>
    </AuthProvider>
  )
}
