import { BrowserRouter } from 'react-router-dom'

import { AppProviders } from './providers'
import AppRoutes from './router'
import { AppLayout } from '../components/layout/AppLayout'

function App() {
  return (
    <BrowserRouter>
      <AppProviders>
        <AppLayout>
          <AppRoutes />
        </AppLayout>
      </AppProviders>
    </BrowserRouter>
  )
}

export default App
