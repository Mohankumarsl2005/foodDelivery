# FoodExpress Frontend

React 19 + Vite + TypeScript SPA for the FoodDelivery platform.

## Structure

```
src/
├── app/            App shell, router, global providers
├── components/     common (Spinner, ErrorMessage, EmptyState),
│                   layout (Navbar, Footer, AppLayout), ui (Button, Field)
├── context/        AuthContext (JWT session), CartContext (Redis cart sync)
├── features/       auth, restaurant, food, cart, order, payment,
│                   notification, admin — each with pages/components/
│                   services/hooks/types
├── services/       apiClient (fetch + JWT + ApiError), apiError
├── hooks/          useFetch, useDebounce
├── types/          shared domain models
├── utils/          format (currency/date), storage (token)
└── styles/         global.css + variables.css design tokens
```

## Commands

```bash
npm install
npm run dev       # dev server on :5173, proxies /api and /uploads to :8080
npm run build     # strict type-check + production bundle into dist/
npm run preview   # serve the production build locally
```

## Configuration

Copy `.env.example` to `.env` to override the API base:

```
VITE_API_URL=http://localhost:8080/api
```

Unset, the app calls relative `/api/...` paths — the Vite dev proxy (and the
nginx config in `infrastructure/docker/`) forwards them to the backend, so no
CORS setup is needed in development.

## Roles in the UI

- Customer: browse, cart, checkout, pay, orders, notifications
- Restaurant owner: manage restaurants/menus (UI entry points ready via
  services; admin console is read-mostly in this release)
- Admin: `/admin` dashboard (stats, user management, all orders)
