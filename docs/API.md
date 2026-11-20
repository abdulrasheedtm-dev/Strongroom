# Strongroom API reference

This reference was written from the code. It covers all 21 REST endpoints and the WebSocket channel.

- [Conventions](#conventions)
- [Errors](#errors)
- [Rate limits](#rate-limits)
- [Public endpoints](#public-endpoints)
- [Customer endpoints](#customer-endpoints)
- [Admin endpoints](#admin-endpoints)
- [WebSocket](#websocket)
- [Limitations](#limitations)

## Conventions

| Topic | Rule |
|---|---|
| Base URL | `http://localhost:8080` in development |
| Format | JSON in and out, `Content-Type: application/json` |
| Authentication | `Authorization: Bearer <access token>` on every endpoint except the public ones below |
| Roles | Customer endpoints need role `CUSTOMER`. Admin endpoints need role `ADMIN`. A mismatch returns `403` |
| Money | JSON numbers. An amount must be above zero, with at most 17 integer digits and 2 decimals. Balances and amounts are decimals on the server, never floating point |
| Account numbers | `SR` followed by 12 digits, for example `SR219511515431` |
| Dates | Local date-times with no timezone, for example `2026-11-06T12:27:39.627111` |
| Idempotency | Transfers and deposits need an `Idempotency-Key` header holding a UUID. See [Idempotency](#idempotency) |

### Idempotency

`POST /api/customer/v1/transfer` and `POST /api/admin/v1/accounts/{accountId}/deposits` require an `Idempotency-Key` header whose value is a UUID.

| Situation | Result |
|---|---|
| New key | The money moves once, and the response is returned |
| Same key, same details | The original response is returned and nothing moves again |
| Same key, different details (amount, or the accounts involved) | `409 Conflict` and nothing moves |
| Two identical requests at the same time | One movement. Both callers receive the same result |
| Missing header | `400`, error `Idempotency Key Missing` |
| Header is not a UUID | `400`, message `Idempotency key must be a valid UUID` |

A key is remembered permanently. Use a new UUID for each new intent.

### Pagination

Paged endpoints take `page` (from 0, default 0) and `size` (default 20, maximum 100). They return a Spring page object:

```json
{
  "content": [ ],
  "number": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true,
  "empty": true
}
```

The response also contains the standard `pageable` and `sort` objects. Sorting is fixed on the server.

| Endpoint | Order |
|---|---|
| Customer accounts | Newest first, then highest id |
| Ledger (all and per account) | Newest first, then highest id |
| Notifications | Newest first, then highest id |
| Admin customers | Highest id first |
| Admin customer accounts | Highest id first |

Invalid paging returns `400`. The message is `Invalid page details` (negative page, or size below 1) or `Invalid page size` (size above 100). The notifications endpoint uses the message `Invalid pagination details`.

## Errors

Application errors share one shape:

```json
{ "status": 409, "error": "Conflict", "message": "User with this email already exist" }
```

Validation errors put the field first, as `field:message`, and report only the first problem found:

```json
{ "status": 400, "error": "Bad Request", "message": "amount:must be greater than 0.00" }
```

| Status | Meaning in this API |
|---|---|
| `400` | Validation failure, a business rule (insufficient balance, inactive account, same account, closed account rules), malformed JSON (`Malformed JSON`), a wrong data type (`Wrong data type`), or a missing `Idempotency-Key` header |
| `401` | Wrong credentials at login, a missing, malformed or expired access token, or a refresh token problem (reuse, expired, session revoked) |
| `403` | Wrong role, or a deactivated customer trying to move money or refresh a session |
| `404` | The resource does not exist, **or belongs to someone else**. Both look the same on purpose. Unknown URLs return `No such endpoint exists` |
| `405` | Wrong HTTP method (`Incorrect method`) |
| `409` | Duplicate email, or an idempotency key reused with different details |
| `429` | Rate limit reached. The `Retry-After` header holds the seconds to wait |
| `500` | Unexpected server error, with a generic message |
| `503` | Redis is unavailable, so rate-limited endpoints refuse to run (the server itself keeps running). The message is `The service is temporarily unavailable. Please try again shortly.` Also returned if the bootstrap row is missing |

`401` and `403` responses produced by the security layer itself (a missing, invalid or expired token, or the wrong role) have an empty body and a `WWW-Authenticate` header. Clients should handle an empty body.

## Rate limits

Counted per client IP address over a 60-second window, using Redis. A request over the limit returns `429` with `Retry-After`. If Redis is down, these endpoints return `503`, and the server keeps running. Money endpoints are not rate limited.

| Endpoint | Limit |
|---|---|
| `POST /api/auth/v1/login` | 5 |
| `POST /api/auth/v1/refresh` | 10 |
| `POST /api/auth/v1/register` | 5 |
| `POST /api/auth/v1/logout` | 5 |
| `POST /api/auth/v1/bootstrap` | 5 |

No other endpoint is rate limited.

## Public endpoints

### `POST /api/auth/v1/register`

Creates a customer profile. The email is trimmed and lowercased.

Request:

```json
{ "email": "customer@example.com", "password": "Str0ng!Passw0rd" }
```

Password rule: 8 to 72 characters, with a digit, a lowercase letter, an uppercase letter and a non-alphanumeric character.

| Status | When |
|---|---|
| `201` | Created, with no body |
| `400` | Validation, for example `email:Invalid email format` |
| `409` | `User with this email already exist` |
| `429` | Rate limit |

### `POST /api/auth/v1/login`

Request: `{ "email": "...", "password": "..." }`

Response `200`:

```json
{ "email": "customer@example.com", "accessToken": "<jwt>", "refreshToken": "<opaque>" }
```

The access token is a signed JWT. Its claims are `sub` (the user ID as a string), `role` (`CUSTOMER` or `ADMIN`), `iss` and `exp`.

| Status | When |
|---|---|
| `400` | Missing or malformed email, or a blank password |
| `401` | `Invalid email or password`. The same message is returned for a wrong password, an unknown email and a disabled account |
| `429` | Rate limit |

### `POST /api/auth/v1/refresh`

Request: `{ "refreshToken": "<token>" }`

Response `200`: the same shape as login, with a **new** refresh token. The token that was sent is now revoked.

| Status | Message | When |
|---|---|---|
| `400` | `No such token exists` | The token is unknown |
| `400` | `refreshToken:Refresh token must be provided` | The field is blank |
| `401` | `Token reuse detected` | A revoked token was presented. The whole token family is revoked |
| `401` | `Your session is no longer available. Please sign in again` | The family was revoked, for example by logout or an earlier reuse |
| `401` | `This session is no longer active. Please login again.` | The refresh token has expired |
| `403` | `An inactive user cannot gain access.` | The customer is disabled |
| `429` | | Rate limit |

### `POST /api/auth/v1/logout`

Request: `{ "refreshToken": "<token>" }`. It needs no access token, because the refresh token is the credential.

Response `200`: a JSON boolean (`true` when the session was revoked). After logout, the family is revoked, so a later refresh returns `401`. If Redis is down, logout returns `503` and nothing is revoked. The web interface still clears its own stored tokens in that case, so the refresh token stays valid on the server until it expires.

### `POST /api/auth/v1/bootstrap`

Creates the first administrator. It works once, then refuses further calls.

Request:

```json
{ "strongRoomSecretKey": "<STRONGROOM_ADMIN_BOOTSTRAP_KEY>", "email": "admin@example.com", "password": "Str0ng!Passw0rd" }
```

| Status | Message | When |
|---|---|---|
| `201` | | The administrator was created and bootstrap is now disabled |
| `400` | `Invalid Secret Key` | The key is wrong |
| `400` | `strongRoomSecretKey:must not be blank` | The key is missing |
| `400` | `Initial Admin has already been created` | Bootstrap was already used. The key is checked first, so this message is only shown to someone with the correct key |
| `409` | | The email already exists |
| `429` | | Rate limit |

### `GET /api/health`

Response `200` with the plain text `Up and running`.

## Customer endpoints

All need role `CUSTOMER`.

### `GET /api/customer/v1/me`

Response `200`: `{ "id": 2, "email": "customer@example.com" }`

### `GET /api/customer/v1/accounts`

Paged list of the caller's accounts. Items:

```json
{ "id": 1, "accountNumber": "SR219511515431", "balance": 0.00, "status": "ACTIVE", "createdAt": "2026-11-06T12:27:39.627111" }
```

Accounts are found through the token, so there is no way to request another customer's accounts. `status` is `ACTIVE`, `BLOCKED` or `CLOSED`.

### `POST /api/customer/v1/accounts`

Opens an account with a zero balance and status `ACTIVE`. No body.

| Status | When |
|---|---|
| `201` | The new account, in the shape above |
| `400` | The customer is inactive |
| `503` | A unique account number could not be generated after three attempts |

### `POST /api/customer/v1/transfer`

Moves money between two accounts. Needs the `Idempotency-Key` header.

Request:

```json
{ "senderAccountNumber": "SR444260376329", "receiverAccountNumber": "SR451947155468", "amount": 786.00 }
```

Response `200`:

```json
{ "transferId": 1, "senderAccountNumber": "SR444260376329", "receiverAccountNumber": "SR451947155468", "amount": 786.00, "createdAt": "2026-11-07T13:14:47.741946" }
```

The sender must be an active account owned by the caller. The receiver may belong to anyone, but must be active.

| Status | Message | When |
|---|---|---|
| `400` | `Insufficient balance.` | The sender's balance is too low |
| `400` | `Invalid transaction destination` | Sender and receiver are the same account |
| `400` | `Sender account is not active` or `Receiver account is not active` | Either account is blocked or closed |
| `400` | `amount:must be greater than 0.00` | Zero or negative amount |
| `400` | `amount:numeric value out of bounds (<17 digits>.<2 digits> expected)` | More than two decimals, or too many digits |
| `400` | `Idempotency key must be a valid UUID` | The header is not a UUID |
| `400` | `Idempotency Key Missing` (error) | No header |
| `403` | `Deactivated users cannot perform transaction` | The caller is disabled |
| `404` | `No sender account found:...` or `No receiver account found:...` | The account number does not exist |
| `404` | `Resource not found` (error `Resource Unavailable`) | The sender account belongs to someone else |
| `409` | `Invalid transaction please try again` | The key was used with different details |

### `GET /api/customer/v1/transactions`

Paged ledger across all of the caller's accounts. Items:

```json
{
  "ledgerId": 27, "depositId": null, "transferId": 7, "accountNumber": "SR444260376329",
  "entryType": "DEBIT", "amount": 100.00,
  "senderAccountNumber": "SR444260376329", "receiverAccountNumber": "SR451947155468",
  "createdAt": "2026-11-07T14:00:28.477074"
}
```

`entryType` is `CREDIT` or `DEBIT`. A deposit entry has `depositId` set and the transfer fields null. A transfer entry has `transferId`, `senderAccountNumber` and `receiverAccountNumber` set.

### `GET /api/customer/v1/transactions/{accountNumber}`

The same, for one account. `404` if the account does not exist or belongs to someone else.

### `GET /api/customer/v1/notifications`

Paged notifications. Items:

```json
{ "notificationId": 23, "referenceId": 9, "type": "TRANSFER_RECEIVED", "message": "You successfully received ₹1092.00 from account ending 5468", "isRead": false, "createdAt": "2026-11-07T15:30:38.5901" }
```

`type` is `TRANSFER_SENT`, `TRANSFER_RECEIVED` or `DEPOSIT_COMPLETED`. `referenceId` is the transfer ID, or the deposit ID for a deposit notification.

### `PATCH /api/customer/v1/notifications/{notificationId}/read`

Marks one notification as read. Response `204` with no body, also when it was already read. `404` if it does not exist or belongs to someone else.

## Admin endpoints

All need role `ADMIN`.

### `GET /api/admin/v1/customers`

Paged customers. Items: `{ "id": 2, "email": "customer@example.com", "isEnabled": true }`

### `GET /api/admin/v1/customers/{userId}/accounts`

Paged accounts of one customer, in the same shape as the customer endpoint.

### `PATCH /api/admin/v1/customers/{userId}/status`

Request: `{ "enabled": false }`. The field is required. Response `204`.

| Status | Message | When |
|---|---|---|
| `400` | `An Admin cannot be modified through the customer-status endpoint` | The target is an administrator |
| `404` | `No user with this ID:...` | Unknown user |

A disabled customer cannot log in, cannot move money, and cannot refresh a session.

### `PATCH /api/admin/v1/accounts/{accountId}/status`

Request: `{ "status": "BLOCKED" }`, where status is `ACTIVE`, `BLOCKED` or `CLOSED`. Response `204`. Setting the current status again does nothing.

| Status | Message | When |
|---|---|---|
| `400` | `A closed account cannot be activated` or `A closed account cannot be blocked` | The account is already closed |
| `404` | `No account found with this ID:...` | Unknown account |

Closing does not check the balance. Funds on a closed account stay there.

### `POST /api/admin/v1/accounts/{accountId}/deposits`

Credits an account. Needs the `Idempotency-Key` header.

Request:

```json
{ "amount": 10000.00, "fundingReference": "Opening deposit" }
```

`fundingReference` is required and at most 100 characters. Response `201`:

```json
{ "depositId": 3, "accountNumber": "SR444260376329", "amount": 10000.00, "createdAt": "2026-11-06T13:15:40.184336" }
```

| Status | Message | When |
|---|---|---|
| `400` | `Requested account is inactive` | The account is blocked or closed |
| `400` | `fundingReference:must not be blank`, or an `amount:` message | Validation |
| `403` | `Deactivated users cannot perform transaction` | The account's owner is disabled |
| `404` | `No account found for ID:...` | Unknown account |
| `409` | `Invalid transaction please try again` | The key was used with different details |

### `POST /api/admin/v1/admins`

Creates another administrator. Request: `{ "email": "...", "password": "..." }`, with the same password rule as registration. Response `201`. `409` if the email exists.

### `GET /api/admin/v1/event/stats`

Response `200`: `{ "published": 80, "unpublished": 0 }`. It counts outbox rows already published to Kafka and those still waiting.

## WebSocket

| Item | Value |
|---|---|
| URL | `ws://localhost:8080/ws` (a plain WebSocket, not SockJS) |
| Origin | Must equal `FRONTEND_URL` |
| Connect | Send `Authorization: Bearer <access token>` in the STOMP `CONNECT` frame. A missing, malformed or invalid token is rejected |
| Subscribe | `/user/queue/notifications` only. Any other destination is rejected |
| Payload | One JSON object per notification |

Payload:

```json
{ "notificationId": 25, "userId": 2, "referenceId": 10, "type": "TRANSFER_RECEIVED", "message": "You successfully received ₹102.00 from account ending 5468", "createdAt": "2026-11-07T16:04:50.262316" }
```

Each user receives only their own notifications. Delivery is best effort and happens after the database commit. The notification itself is stored in MySQL, so the REST endpoint is the source of truth after a missed push.

## Limitations

- The access token is checked only when the WebSocket connects, not on every frame.
- The API has no endpoint that lists administrators, all accounts or all transactions, or that fetches a single customer.
- Idempotency keys are kept forever, and a key is compared by its details, not by a stored request hash.
- Dates have no timezone.
- Only the five endpoints in the rate-limit table are limited.
- Amounts are in a single currency.
