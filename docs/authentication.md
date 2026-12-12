# Authentication

The platform uses stateless JWT bearer authentication with role-based
authorization. No server-side sessions exist; the API scales horizontally
without sticky routing.

## Token format

- Algorithm: HS256, secret from `jwt.secret` (`JwtConfig` properties, ≥ 32
  bytes required by `Keys.hmacShaKeyFor`).
- Claims: `sub` = normalized email, `iat`, `exp`
  (`jwt.expiration`, default 15 minutes).
- Issued by `POST /api/auth/login`; response:
  `{ "accessToken": "…", "tokenType": "Bearer", "expiresIn": 900 }`.

## Request lifecycle

1. `JwtAuthenticationFilter` (once per request) reads the
   `Authorization: Bearer <token>` header.
2. The token signature and expiry are verified (`JwtService`); the subject is
   loaded through `CustomUserDetailsService` (which also rejects disabled
   accounts).
3. A `UsernamePasswordAuthenticationToken` with the user's roles is stored in
   the `SecurityContext` for the request.
4. Invalid/expired tokens produce a JSON 401 body from the authentication
   entry point; requests without a token simply proceed unauthenticated and
   are rejected by the authorization rules where required.

## Roles and endpoint matrix

| Role | Capabilities |
| ---- | ------------ |
| `CUSTOMER` | register, browse, cart, checkout, orders, payments, notifications |
| `RESTAURANT_OWNER` | manage own restaurants, menus and item images |
| `ADMIN` | everything owners can do, plus `/api/admin/**`, owner onboarding, notifications |
| `DELIVERY_PARTNER` | reserved for the future delivery module |

Fine-grained ownership rules live in the services, e.g. a restaurant owner can
only update restaurants they own (`RestaurantService.checkOwnershipOrAdmin`)
and customers can only read their own orders/payments
(`OrderRepository.findByIdAndUser_Email`).

## Account lifecycle

- `POST /api/users/register` always creates `CUSTOMER` accounts; the requested
  role is never trusted from the client.
- `RESTAURANT_OWNER` accounts are created by an admin via
  `POST /api/users/restaurant-owner`.
- In `dev` (and integration-test) profiles, `AdminAccountInitializer` seeds
  `admin@example.com` / `ChangeThisAdmin123!` when no admin exists — change
  this immediately in any shared environment.
- Admins can disable accounts via `PATCH /api/admin/users/{id}/enabled`;
  disabled users fail login and are rejected on existing tokens (user details
  are reloaded per request).

## Frontend handling

- The SPA stores the access token in `localStorage` (`src/utils/storage.ts`).
- `apiClient` attaches the `Authorization` header to every request and clears
  the stored token when the API answers `401`.
- `AuthContext` fetches `GET /api/users/me` on load to restore the session and
  exposes `isAdmin/isCustomer/isOwner` helpers used by the router and navbar.

## Production checklist

- [ ] Set a strong `JWT_SECRET` (32+ random bytes) via environment; the prod
      profile refuses to start without it.
- [ ] Shorten `JWT_EXPIRATION_MS` and add a refresh-token flow if longer
      sessions are needed.
- [ ] Serve over HTTPS only; tokens are bearer credentials.
- [ ] Replace the seeded admin password.
