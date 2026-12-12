import type { ReactNode } from 'react'

import Navbar from './Navbar'
import Footer from './Footer'

export function AppLayout({ children }: { children: ReactNode }) {
  return (
    <div className="app-shell">
      <Navbar />
      <main className="app-content">{children}</main>
      <Footer />
    </div>
  )
}
