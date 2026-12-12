# API documentation

Base URL: `http://localhost:8080` (all paths below are relative to `/api`).
A machine-readable OpenAPI 3 description is served at
**`GET /v3/api-docs`** — point any OpenAPI viewer at it. Errors always use the
same JSON body:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Quantity must be between 1 and 100",
  "path": "/api/cart/items",
  "timestamp": "2026-12-12T10:00:00Z"
}
```

## Authentication

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| POST | `/api/auth/login` | – | `{email, password}` → `{accessToken, tokenType, expiresIn}` |
| POST | `/api/users/register` | – | Creates a `CUSTOMER`; auto-login afterwards |
| POST | `/api/users/restaurant-owner` | ADMIN | Creates a `RESTAURANT_OWNER` |
| GET | `/api/users/me` | any | Profile of the authenticated user |
| GET | `/api/users/{id}` | any | Profile by id |
| GET | `/api/users/email?email=` | any | Profile by email |

## Restaurants & menu

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| GET | `/api/restaurants` | – | List restaurants |
| GET | `/api/restaurants/{id}` | – | Restaurant by id |
| POST | `/api/restaurants` | OWNER/ADMIN | Create (starts closed, owner = caller) |
| PUT | `/api/restaurants/{id}` | owner/ADMIN | Update profile |
| DELETE | `/api/restaurants/{id}` | owner/ADMIN | Delete |
| GET | `/api/restaurants/{rid}/food-items` | – | Available menu items |
| POST | `/api/restaurants/{rid}/food-items` | owner/ADMIN | Add item |
| PUT | `/api/restaurants/{rid}/food-items/{fid}` | owner/ADMIN | Update item |
| DELETE | `/api/restaurants/{rid}/food-items/{fid}` | owner/ADMIN | Delete item |
| POST | `/api/restaurants/{rid}/food-items/{fid}/image` | owner/ADMIN | Multipart `file` (≤5 MB, png/jpg/webp/gif) → sets `imageUrl` |

## Cart (Redis-backed)

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| GET | `/api/cart` | CUSTOMER | Current cart |
| POST | `/api/cart/items` | CUSTOMER | `{foodItemId, quantity}` (1–100) |
| PUT | `/api/cart/items/{foodItemId}` | CUSTOMER | `{quantity}` (0 removes) |
| DELETE | `/api/cart/items/{foodItemId}` | CUSTOMER | Remove item |
| DELETE | `/api/cart` | CUSTOMER | Clear cart |
| POST | `/api/cart/checkout` | CUSTOMER | Place order from cart; clears it; returns 201 + order |

Carts enforce a single restaurant per cart, refresh the price snapshot on
re-add, and expire after 7 days.

## Orders & items

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| POST | `/api/orders` | CUSTOMER | Direct order: `{items: [{foodItemId, quantity}]}` |
| GET | `/api/orders` | CUSTOMER | Own orders, newest first |
| GET | `/api/orders/{id}` | CUSTOMER | Own order incl. items |
| GET | `/api/order-items` | CUSTOMER | Own order items |
| POST | `/api/order-items` | CUSTOMER | Add item while order is `PLACED` |
| GET | `/api/order-items/{id}` | CUSTOMER | Own order item |
| DELETE | `/api/order-items/{id}` | CUSTOMER | Remove item while `PLACED` |

Rules: all items of an order must belong to one restaurant, duplicates are
rejected, items can only change while the order is `PLACED`.

## Payments

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| POST | `/api/payments/order/{orderId}?paymentMethod=UPI` | CUSTOMER | Create `PENDING` payment |
| POST | `/api/payments/{id}/confirm` | CUSTOMER | Run through gateway → `SUCCESS`/`FAILED`; on success order → `CONFIRMED` |
| GET | `/api/payments/{id}` | CUSTOMER | Own payment |
| GET | `/api/payments/order/{orderId}` | CUSTOMER | Payment of an order |

Methods: `CASH_ON_DELIVERY` (cannot be paid online), `UPI`, `CARD`,
`NET_BANKING`. The bundled gateway is a deterministic mock; swap
`PaymentGateway` implementations for a real PSP.

## Notifications

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| GET | `/api/notifications/me` | any | Own notifications, newest first |
| PATCH | `/api/notifications/{id}/read` | owner | Mark as read |
| POST | `/api/notifications?userId=&message=` | ADMIN | Create a notification |

Order events flow Kafka → `OrderCreatedConsumer`, which creates the
"Your order #X … has been placed" notification automatically.

## Admin

| Method | Path | Auth | Description |
| ------ | ---- | ---- | ----------- |
| GET | `/api/admin/stats` | ADMIN | User/restaurant/menu/order counts + gross revenue |
| GET | `/api/admin/users` | ADMIN | All users |
| PATCH | `/api/admin/users/{id}/enabled?enabled=` | ADMIN | Enable/disable account |
| GET | `/api/admin/orders` | ADMIN | All orders |

## Status codes

`400` validation/illegal request · `401` missing/invalid JWT · `403` wrong
role or not the owner · `404` unknown resource · `409` business conflict
(duplicate payment, closed item, illegal status transition) · `500` fallback.
