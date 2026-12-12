# Architecture

FoodDelivery is a two-module monorepo: a Spring Boot 4 REST API (`backend/`)
and a React 19 SPA (`frontend/`). This document describes how the pieces fit
together, where the platform is heading, and which patterns guard
consistency.

## High-level view

```
Browser (React SPA, Vite)
    │  HTTPS, JSON + JWT bearer tokens
    ▼
Backend (Spring Boot 4, Java 21)
    ├── Controllers          REST endpoints, one per feature module
    ├── Services             business rules, validation, orchestration
    ├── Repositories         Spring Data JPA (PostgreSQL)
    ├── Redis                shopping carts (7-day TTL)
    ├── Kafka                order-created events (via transactional outbox)
    └── Local storage        uploaded food images (/uploads)
```

## Backend module layout

Each business capability is a self-contained package
(`com.fooddelivery.<feature>`), always split into the same five layers:

| Layer        | Purpose                                        |
| ------------ | ---------------------------------------------- |
| `controller` | HTTP surface, request validation, auth context |
| `service`    | Business rules and transactions                |
| `repository` | Spring Data JPA interfaces                     |
| `entity`     | JPA entities and domain enums                  |
| `dto`        | Request/response records (validation rules)    |

Cross-cutting code lives in dedicated packages:

- `common/exception` – domain exceptions (`NotFoundException`,
  `ConflictException`, …) plus `GlobalExceptionHandler`, which turns every
  failure into a consistent JSON `ErrorResponse`.
- `common/response` – the `ApiResponse<T>` envelope for payload-free
  mutations and the OpenAPI docs endpoint.
- `common/validation` – reusable bean-validation annotations (`@ValidPhone`).
- `common/util` – `AuthUtils` for resolving the authenticated principal.
- `config/` – `SecurityConfig` (stateless JWT), `CorsConfig`, `JwtConfig`
  properties, `RedisConfig`, `KafkaConfig`, `OpenApiConfig`.
- `infrastructure/` – technology adapters: Kafka topics and consumers, the
  transactional outbox, file storage, the startup health runner.

## Request flow: placing an order

1. `POST /api/cart/items` – the cart lives in Redis (`fooddelivery:cart:<email>`),
   price snapshots are taken when the item is added.
2. `POST /api/cart/checkout` – `CartService` converts the cart into a
   `CreateOrderRequest` and delegates to `OrderService`.
3. `OrderService.createOrder` validates role, availability, duplicates and the
   single-restaurant rule, persists the order + items, and writes an
   `OrderCreatedEvent` JSON row into the `outbox_events` table **inside the
   same transaction**.
4. `OutboxPublisher` (scheduled every 5 s) publishes committed outbox rows to
   Kafka (`order-created`) and marks them `published_at`. Delivery is
   at-least-once.
5. `OrderCreatedConsumer` consumes the event and writes a notification for the
   customer (`notifications` table), which the SPA shows in the bell menu.
6. `POST /api/payments/order/{id}` creates a `PENDING` payment;
   `POST /api/payments/{id}/confirm` runs it through the `PaymentGateway`
   abstraction (a deterministic mock implementation), and on success advances
   the order `PLACED -> CONFIRMED` using the `OrderStatusTransitions` state
   machine.

## Security model

- Stateless JWT (HS256) issued by `POST /api/auth/login`; the filter chain in
  `SecurityConfig` rejects invalid tokens with a JSON 401 body.
- Roles: `CUSTOMER`, `RESTAURANT_OWNER`, `ADMIN`, `DELIVERY_PARTNER`.
  Endpoint-level rules live in `SecurityConfig`; ownership checks (e.g. a
  restaurant owner may only edit their own menu) live in the services.
- Public surface: restaurant browsing, registration, login, actuator
  health/prometheus, Swagger/OpenAPI files and uploaded images.
- See `authentication.md` for the full protocol.

## Data ownership

- PostgreSQL holds the system of record (users, restaurants, menus, orders,
  payments, notifications, outbox).
- Redis holds only volatile state (carts); losing it never loses money data.
- Kafka carries integration events; the outbox table is the durable buffer.

## Frontend structure

`src/app` (routing, providers), `src/components` (layout + shared UI),
`src/features/<feature>` (pages, components, services, hooks, types) and
`src/context` (`AuthContext`, `CartContext`). The API client
(`src/services/apiClient.ts`) attaches the stored JWT, normalizes errors into
`ApiError` and uses a relative `/api` base so the same build works behind the
nginx proxy in Docker.

## Scaling notes

The backend is stateless (JWT + Redis/Postgres/Kafka outside), so it scales
horizontally behind any load balancer. Kafka partitions (`order-created`, 3)
allow multiple consumer instances; the outbox publisher is safe to run
per-instance because rows are claimed transactionally by `published_at`.
