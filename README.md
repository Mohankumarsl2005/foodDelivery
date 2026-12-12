# FoodExpress — Food Delivery Platform

A full-stack food delivery application: a **Spring Boot 4 (Java 21)** REST API
and a **React 19 (Vite + TypeScript)** single-page app, backed by PostgreSQL,
Redis and Kafka.

```
foodDelivery/
├── backend/                     Spring Boot API (Maven)
│   └── src/main/java/com/fooddelivery/
│       ├── config/              Security, CORS, JWT, Redis, Kafka, OpenAPI
│       ├── common/              exception, response, validation, util
│       ├── auth/                controller, service, dto, security (JWT)
│       ├── user/                controller, service, repository, entity, dto
│       ├── restaurant/          controller, service, repository, entity, dto
│       ├── food/                controller, service, repository, entity, dto
│       ├── cart/                controller, service, entity, dto (Redis-backed)
│       ├── order/               controller, service, repository, entity, dto, event
│       ├── payment/             controller, service, repository, entity, dto, gateway
│       ├── notification/        controller, service, repository, entity
│       ├── admin/               controller, service
│       └── infrastructure/      kafka, redis, storage, outbox
├── frontend/                    React SPA (Vite, TypeScript strict)
│   └── src/
│       ├── app/                 App, router, providers
│       ├── components/          common, layout, ui
│       ├── features/            auth, restaurant, food, cart, order,
│       │                        payment, notification, admin
│       ├── context/             AuthContext, CartContext
│       ├── services/            apiClient, apiError
│       ├── hooks/               useFetch, useDebounce
│       ├── types/               models, api
│       ├── utils/               format, storage
│       └── styles/              global.css, variables.css
├── infrastructure/              docker, postgres, redis, kafka, monitoring
├── docs/                        architecture, database, API, auth, deployment
└── .github/workflows/           backend-ci, frontend-ci
```

## Features

- **Auth**: JWT (HS256) login, role-based access (`CUSTOMER`,
  `RESTAURANT_OWNER`, `ADMIN`), owner onboarding by admins, account
  enable/disable.
- **Restaurants & menus**: owners publish restaurants and menu items; images
  upload to `/uploads` (5 MB, png/jpg/webp/gif).
- **Cart**: Redis-backed with 7-day TTL, price snapshots, single-restaurant
  rule; checkout converts the cart into an order.
- **Orders**: validated placement (availability, duplicates, restaurant
  consistency), editable while `PLACED`, explicit state machine for status
  transitions.
- **Payments**: per-order payment with method selection; a deterministic mock
  gateway behind the `PaymentGateway` interface advances
  `PLACED → CONFIRMED` on success.
- **Events**: order-created events go through a **transactional outbox** and
  are published to Kafka by a scheduled relay; a consumer writes customer
  notifications, which the UI shows in a live bell menu.
- **Admin**: platform statistics (counts + gross revenue), user management,
  all-orders view.
- **Docs & observability**: OpenAPI 3 JSON at `/v3/api-docs`, Prometheus
  metrics at `/actuator/prometheus`.

## Quick start

```bash
# 1. infrastructure (postgres + redis + kafka)
docker compose up -d
./infrastructure/kafka/topics.sh

# 2. backend  (port 8080)
cd backend
SPRING_PROFILES_ACTIVE=dev JWT_SECRET=dev-only-secret-key-change-me-32bytes! ./mvnw spring-boot:run

# 3. frontend (port 5173, proxies /api and /uploads to 8080)
cd ../frontend
npm install && npm run dev
```

Seeded dev admin: `admin@example.com` / `ChangeThisAdmin123!` — register a
customer account from the UI to order. The full Docker variant (SPA served by
nginx, backend behind it) lives in `infrastructure/docker/docker-compose.yml`;
see `docs/deployment.md` for configuration and the production checklist.

## Testing

```bash
cd backend
./mvnw test          # unit tests (Mockito) + integration tests (Testcontainers:
                     # real PostgreSQL, Redis, Kafka — requires Docker)
cd ../frontend
npm run build        # strict type-check + production build
```

Integration tests cover the full customer journey: register → login → owner
publishes a menu → cart → checkout → payment → order confirmed, plus the
Kafka → notification pipeline.

## API documentation

Machine-readable OpenAPI 3 at `http://localhost:8080/v3/api-docs` (no extra
dependency). A curated reference lives in `docs/api-documentation.md`.

> **Swagger UI (optional):** the project intentionally ships without the
> `io.springdoc` dependency. To add the interactive UI, add
> `springdoc-openapi-starter-webmvc-ui` (3.x for Boot 4) to `backend/pom.xml`
> — it serves `/swagger-ui.html` alongside the existing `/v3/api-docs`.

## Documentation

| File | Contents |
| ---- | -------- |
| `docs/architecture.md` | system design, module layout, request flows |
| `docs/database-design.md` | schema, relationships, money & status rules |
| `docs/api-documentation.md` | endpoint reference with payloads and roles |
| `docs/authentication.md` | JWT protocol, roles, lifecycle, hardening |
| `docs/deployment.md` | local setup, Docker, env vars, production checklist |

## License

MIT — see [LICENSE](LICENSE).
