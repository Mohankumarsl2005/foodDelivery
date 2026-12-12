# Restructure notes (what changed in this conversion)

The project was converted from a flat `com.foodDelivery` package layout into
the target nested skeleton (`com.fooddelivery`, layers per feature), and every
empty skeleton directory was filled with working code.

## Backend

Package reorganization (`com.foodDelivery` -> `com.fooddelivery`):

| Old (flat)                  | New (nested)                                        |
| --------------------------- | --------------------------------------------------- |
| `Auth`                      | `auth/{controller,service,dto,security}`            |
| `config.JwtService`         | `auth/security/JwtService`                          |
| `config.JwtAuthenticationFilter` | `auth/security/JwtAuthenticationFilter`        |
| `common.CustomUserDetailsService` | `auth/security/CustomUserDetailsService`      |
| `foodItem`                  | `food/{controller,service,repository,entity,dto}`   |
| `orderItem`                 | merged into `order` (`orderItem.OrderItemRequest` -> `order.dto.OrderItemAddRequest`, `orderItem.OrderItemResponse` -> `order.dto.OrderItemDetailResponse`) |
| `event`                     | `order/event` + `infrastructure/kafka`              |
| `dto.OrderItemResponse`     | `order/dto/OrderItemResponse`                       |
| `restaurant.RestaurantNotFoundException` | `common/exception/RestaurantNotFoundException` |
| `InfrastructureHealthRunner` (config) | `infrastructure/InfrastructureHealthRunner` |

Filled skeleton gaps (all new, working code):

- `common/exception`: `ApiException` family + `GlobalExceptionHandler` returning
  consistent JSON `ErrorResponse`.
- `common/response`: `ApiResponse<T>` envelope + OpenAPI docs endpoint.
- `common/validation`: `@ValidPhone` (used on user + restaurant DTOs).
- `common/util`: `AuthUtils` (deduplicated principal handling in controllers).
- `config`: `CorsConfig`, `JwtConfig` (typed properties), `RedisConfig`
  (JSON `RedisTemplate`), `KafkaConfig` (topics + JSON producer/consumer),
  `OpenApiConfig`; `PasswordConfig` folded into `SecurityConfig`.
- `cart`: Redis-backed cart module (entity, DTOs, service with single-restaurant
  + price-snapshot rules, controller, checkout into orders).
- `admin`: stats, user management, all-orders view (role ADMIN).
- `infrastructure/kafka`: `KafkaTopics`, `OrderCreatedConsumer` (writes
  notifications from order events).
- `infrastructure/outbox`: transactional outbox (`OutboxEvent`, repository,
  scheduled `OutboxPublisher`) replacing the old in-process event listener —
  order events now survive transaction rollback and broker downtime.
- `infrastructure/storage`: `FileStorageService` + local implementation +
  static serving; food-item image upload endpoint (`imageUrl` end to end).
- `infrastructure/redis`: `CartRedisKeys` namespace utility.
- Config: `application.yml` + `application-dev.yml` + `application-prod.yml`
  (Flyway on, profiles per environment), `db/migration/V1__init_schema.sql`,
  `application-it.yml` for integration tests.
- `pom.xml`: coordinates renamed to `com.fooddelivery:fooddelivery-backend`;
  added actuator + Prometheus registry, awaitility, spring-boot-testcontainers,
  Testcontainers integration base. (springdoc is intentionally NOT included —
  the sandbox Maven mirror blocks `io.springdoc`; the API serves OpenAPI 3 JSON
  at `/v3/api-docs` dependency-free, and the README documents the one-liner to
  add Swagger UI.)
- `Dockerfile`: multi-stage build (no prebuilt jar needed).

Behavior changes worth knowing:

- `POST /api/auth/login` now returns `{accessToken, tokenType, expiresIn}`
  (previously it only authenticated without issuing a token).
- Added `GET /api/users/me`, `GET /api/orders`, `GET /api/orders/{id}`,
  `POST /api/payments/{id}/confirm` (mock gateway), food-item image upload,
  cart endpoints, admin endpoints.
- Notification creation (`POST /api/notifications`) is now ADMIN-only.
- The startup infrastructure ping no longer crashes the app when Redis/Kafka
  are down (logs warnings instead).

## Frontend

- Restructured into `app/`, `components/{common,layout,ui}`, `features/*`
  (pages, components, services, hooks, types), `context/`, `services/`,
  `hooks/`, `types/`, `utils/`, `styles/`.
- **Fixed broken skeleton pieces**: empty `AuthContext.tsx`/`CartContext.tsx`
  implemented; `react-router-dom` actually added to `package.json`; missing
  page CSS created; two competing API clients merged into `services/apiClient.ts`
  + `services/apiError.ts`; placeholder alert() logins replaced by real JWT
  login/registration; cart wired to the backend with checkout flow; admin
  dashboard, notification bell, order history and payment flow built.
- Dependencies pinned; `tsconfig` upgraded to `strict`; Vite dev proxy for
  `/api` + `/uploads`.

## Removed

- `.agents/` + `skills-lock.json` (agent scaffolding, not project code),
  `frontend/.env` (replaced by `.env.example`), old flat sources,
  `eslint.config.js` (its plugins were never installed).

## Verification performed

- Backend: `mvnw test-compile` + full unit suite — **34/34 tests green**.
- Frontend: `tsc -b && vite build` — **compiles clean** (strict mode).
- Integration tests (Testcontainers: PostgreSQL + Redis + Kafka) are included
  and run in CI (`backend-ci.yml`); they need Docker, which this sandbox does
  not have, so they were not executed locally.
