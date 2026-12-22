# Strongroom

> A banking backend where money never moves twice, with a frontend that shows every step.

**All rights reserved.** The source is public for portfolio review only. Viewing and forking on GitHub are fine;
copying, reusing, or redistributing the code is not permitted without permission.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-231F20?logo=apachekafka&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-DC382D?logo=redis&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?logo=jsonwebtokens&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-6.0-3178C6?logo=typescript&logoColor=white)
![Redux Toolkit](https://img.shields.io/badge/Redux%20Toolkit-2-764ABC?logo=redux&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-4-06B6D4?logo=tailwindcss&logoColor=white)
![Node.js](https://img.shields.io/badge/Node.js-24-339933?logo=nodedotjs&logoColor=white)

Strongroom is a small digital bank. Customers open accounts, receive deposits, send money to each other and watch every
movement appear live. Administrators fund accounts, control access and watch the event pipeline. The point of the
project is not the screens, it is what the backend gets right when requests are retried, arrive in parallel, or fail
halfway.

## At a glance

|                |                                                                                                                                                                                                                                 |
|----------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **What it is** | A banking system with accounts, deposits, transfers, a double-entry ledger, live notifications and an admin console                                                                                                             |
| **Backend**    | Java 21, Spring Boot 4.1, Spring Security (JWT), JPA and Hibernate, MySQL 8.0, Kafka, Redis, WebSocket (STOMP)                                                                                                                  |
| **Frontend**   | React 19, TypeScript 6, Redux Toolkit, React Router, Tailwind CSS 4, Vite 8, `@stomp/stompjs`                                                                                                                                   |
| **API size**   | 21 REST endpoints plus one WebSocket channel (full reference in [`docs/API.md`](docs/API.md))                                                                                                                                   |
| **Verified**   | 142 numbered end-to-end checks across 12 phases, plus a concurrency stress test repeated on the final code: 210 parallel transfers, zero balance drift. Every check is listed in [`docs/VERIFICATION.md`](docs/VERIFICATION.md) |
| **Roles**      | `CUSTOMER` and `ADMIN`, with a one-time bootstrap for the first administrator                                                                                                                                                   |
| **Status**     | Version 1: backend, customer interface and admin interface complete                                                                                                                                                             |
| **Tested on**  | Windows, Java 21, Node.js 24.18, MySQL 8.0.44 (local), Redis 8.10.0 and Kafka 4.3.1 in Docker                                                                                                                                   |
| **Data**       | Demo data only. This is a portfolio project, not a real bank                                                                                                                                                                    |
| **Demo video** |[Watch the 3.5-minute Strongroom walkthrough (turn on CC for subtitles)](https://youtu.be/MMogJZL_Foo)                                                                                                                             |

**Jump to:** [Highlights](#highlights) · [Architecture](#architecture) · [Getting started](#getting-started) · [Security model](#security-model) · [Verification](#verification) · [Design decisions](#design-decisions-and-what-they-cost) · [Known limitations](#known-limitations)

## Why this project exists

Most portfolio apps stop at create, read, update and delete. A bank cannot. When a client retries after a timeout, the
money must not move twice. When two transfers hit the same account at the same moment, neither may spend a stale
balance. When the app crashes after the database commit, the event that announces the transfer must not be lost.

Strongroom is built around those questions, and each answer is tested and written down here, including the bug the tests
found along the way.

## Highlights

- **Idempotent transfers and deposits.** Every money movement carries an `Idempotency-Key`. A retry returns the original
  result, a reused key with different details returns `409`, and a unique database constraint catches two identical
  requests arriving at once.
- **No double spend under parallel load.** Accounts are locked in a consistent order, state is re-checked under the
  lock, and balances are changed with atomic SQL updates. 210 parallel transfers produced zero drift.
- **Double-entry ledger.** Every transfer writes a debit and a credit in the same transaction, and every deposit writes
  a credit. A reconciliation query proves balances equal the ledger.
- **Transactional outbox.** The event that announces a transfer is written in the same transaction as the transfer, then
  published to Kafka by a separate publisher. A Kafka outage never loses an event.
- **Live notifications.** Kafka drives a consumer that creates notifications, and a WebSocket pushes them to the
  browser. MySQL stays the source of truth.
- **Theft-aware sessions.** Short-lived JWT access tokens, hashed rotating refresh tokens, and revocation of the whole
  token family if an old token is ever replayed.
- **Real admin tools.** Enable or disable customers, block or close accounts, deposit funds, create administrators and
  watch the outbox.
- **A Ledger Room interface.** A linen and carbon design where the event stream and transfer pipeline show what the
  backend is really doing.

## Screenshots

|                                                                                                                        |                                                                                                                     |
|------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------|
| ![Sign in: the entry screen, with a ledger that records the session as it opens](docs/screenshots/01-sign-in.png)      | ![Overview: balances, accounts, latest ledger entries and the live event stream](docs/screenshots/02-overview.png)  |
| **Sign in.** The entry screen, with a ledger that records the session as it opens.                                     | **Overview.** Balances, accounts, latest ledger entries and the live event stream.                                  |
| ![Transfer: the form and the five-step pipeline that reports real progress](docs/screenshots/03-transfer-pipeline.png) | ![Ledger: every debit and credit on the customer's accounts, filterable by account](docs/screenshots/04-ledger.png) |
| **Transfer.** The form and the five-step pipeline that reports real progress.                                          | **Ledger.** Every debit and credit on the customer's accounts, filterable by account.                               |
| ![Notifications: a paged list with unread markers and mark as read](docs/screenshots/05-notifications.png)             | ![Admin customers: enable or disable customers behind a confirmation](docs/screenshots/06-admin-customers.png)      |
| **Notifications.** A paged list with unread markers and mark as read.                                                  | **Admin: customers.** Enable or disable customers behind a confirmation.                                            |
| ![Admin customer detail: account controls and the deposit form](docs/screenshots/07-admin-customer-detail.png)         | ![Admin system status: published and pending outbox events](docs/screenshots/08-admin-system.png)                   |
| **Admin: customer detail.** Account controls and the deposit form.                                                     | **Admin: system.** Published and pending outbox events.                                                             |

**Live notifications on both sides of a transfer.** The sender and the receiver each see a notice the moment the
transfer posts.

![Live notifications: the sender and the receiver both see a notice appear as the transfer posts](docs/screenshots/09-live-notifications.png)

## Architecture

```mermaid
flowchart LR
    subgraph Client["React + TypeScript client"]
        UI["Ledger Room UI"]
        SOCK["STOMP socket"]
    end
    subgraph API["Spring Boot API"]
        SEC["Security chain<br/>CORS, rate limit, JWT"]
        CTRL["Controllers"]
        SVC["Services and<br/>transaction workers"]
        PUB["Outbox publisher<br/>every 5 seconds"]
        CON["Kafka consumer<br/>creates notifications"]
        PUSH["WebSocket push"]
    end
    MYSQL[("MySQL")]
    REDIS[("Redis")]
    KAFKA{{"Kafka"}}

    UI -->|"REST + JWT"| SEC
    SEC --> CTRL --> SVC --> MYSQL
    SEC -.->|"rate limit counters"| REDIS
    PUB -->|"reads pending events"| MYSQL
    PUB -->|"publishes"| KAFKA
    KAFKA -->|"delivers"| CON
    CON -->|"stores notifications"| MYSQL
    CON --> PUSH --> SOCK --> UI
```

The database is the authority for balances and history. Kafka distributes events and never replaces the database's job
of recording them. Redis only holds rate-limit counters.

## Tech stack

| Layer                  | Choice                                                                                                                  | Why                                                                        |
|------------------------|-------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|
| Language and framework | Java 21, Spring Boot 4.1                                                                                                | Mature transactions, security and messaging support                        |
| Persistence            | MySQL with JPA and Hibernate                                                                                            | Row-level locks and constraints that make financial guarantees enforceable |
| Messaging              | Kafka with a transactional outbox                                                                                       | Events survive crashes and broker outages                                  |
| Rate limiting          | Redis                                                                                                                   | Shared counters with expiry                                                |
| Real time              | WebSocket with STOMP                                                                                                    | Per-user queues for notifications                                          |
| Security               | Spring Security, JWT access tokens, opaque refresh tokens, BCrypt                                                       | Short-lived access with revocable sessions                                 |
| Frontend               | React 19, TypeScript 6, Redux Toolkit, Tailwind CSS 4, Vite 8                                                           | Typed API layer and fast iteration                                         |
| Local infrastructure   | Docker Compose for Redis and Kafka; MySQL 8.0 runs locally                                                              | Small compose file, with the database on the host                          |
| Tests                  | JUnit for backend tests (9 tests), Vitest for frontend logic (26 tests), and recorded end-to-end and concurrency checks | See [Verification](#verification)                                          |

## Project structure

```
strongroom/
├── backend/                      Spring Boot application
│   ├── src/main/java/com/strongroom/bank/
│   │   ├── config/               security, CORS, WebSocket, Kafka, JWT
│   │   ├── controllers/          REST endpoints
│   │   ├── dto/                  request and response records
│   │   ├── entity/               JPA entities
│   │   ├── event/                the notification delivery event
│   │   ├── exception/            typed errors and the global handler
│   │   ├── init/                 bootstrap row seeding at startup
│   │   ├── ratelimit/            Redis-backed rate limit filter
│   │   ├── repository/           Spring Data repositories, locking and atomic queries
│   │   ├── security/             WebSocket authentication interceptor
│   │   ├── service/              business logic, transaction workers, outbox, notifications
│   │   └── utility/              hashing, idempotency key validation, account numbers
│   └── .env.example
├── frontend/
│   ├── .env.example
│   └── src/
│       ├── api/                  HTTP client with single-flight token refresh
│       ├── app/                  store, router, live bridge
│       ├── components/           Ledger Room building blocks
│       ├── features/             auth, accounts, transfers, ledger, notifications, admin, live
│       ├── layouts/              auth shell, customer and admin shells
│       ├── lib/                  money, dates, validation, JWT helpers
│       └── session/              token storage and refresh scheduler
├── docs/
│   ├── API.md                    full API reference
│   ├── VERIFICATION.md           every numbered check, the stress-test runs and the reconciliation queries
│   └── screenshots/
├── docker-compose.yml            Redis and Kafka (MySQL runs locally)
├── V2-ideas.md
└── README.md
```

## Getting started

### Prerequisites

- Java 21
- Node.js 24 (developed and tested with 24.18.0; Vite 8 sets the minimum, so check its release notes before using an
  older version)
- Docker, for Redis and Kafka
- MySQL 8.0, running locally (tested with 8.0.44)

### 1. Start Redis and Kafka

```bash
docker compose up -d
```

This starts Redis 8.10.0 on port 6379 (container `redis-server`) and a single-node Kafka 4.3.1 in KRaft mode on port
9092 (container `local-kafka`). Both image versions are pinned in `docker-compose.yml` to the ones the project was
tested with. Kafka keeps its data in a local `kafka-storage/` folder.

### 2. Create the database

MySQL runs on your machine, not in Docker. Create an empty database, and a user for the application if you do not want
to use an existing one:

```sql
CREATE
DATABASE strongroom;
CREATE
USER 'strongroom'@'localhost' IDENTIFIED BY 'strongroom_dev';
GRANT ALL PRIVILEGES ON strongroom.* TO
'strongroom'@'localhost';
```

The default connection address is `jdbc:mysql://localhost:3306/strongroom` (the `DB_URL` setting below).

### 3. Configure the backend

Copy `backend/.env.example` to `backend/.env`. The example values work as they are for local development.

| Variable                         | Meaning                                                                                                                     |
|----------------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| `DB_URL`                         | JDBC address of the database. The default is `jdbc:mysql://localhost:3306/strongroom`                                       |
| `DB_USERNAME`, `DB_PASSWORD`     | MySQL credentials for the `strongroom` database                                                                             |
| `KAFKA_BOOTSTRAP_SERVER`         | Kafka address. The default is `localhost:9092`                                                                              |
| `JWT_SIGNINGKEY`                 | Base64 text that decodes to at least 32 bytes (HS256 needs a 256-bit key). Generate your own with `openssl rand -base64 32` |
| `JWT_EXPIRATION`                 | Access token lifetime in seconds                                                                                            |
| `REFRESH_TOKEN_EXPIRY_DAY`       | Refresh token lifetime in days                                                                                              |
| `STRONGROOM_IDENTIFIER`          | Issuer written into every access token                                                                                      |
| `STRONGROOM_ADMIN_BOOTSTRAP_KEY` | Secret that allows the one-time creation of the first administrator                                                         |
| `FRONTEND_URL`                   | Exact browser origin of the frontend, used for CORS and the WebSocket origin check                                          |

### 4. Run the backend

```bash
cd backend
./mvnw spring-boot:run        # on Windows: mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. Hibernate creates the tables on first start, and the bootstrap row is seeded
automatically. Start MySQL, Redis and Kafka first. MySQL is required to start the application. The server also starts
and keeps running when Redis or Kafka is down. With Kafka down, payments work and events wait in the outbox until Kafka
returns. With Redis down, the server runs, but login, refresh, register, logout and bootstrap return `503` until Redis
returns, because those endpoints refuse to run without their rate limiter.

### 5. Create the first administrator

Either open `http://localhost:5173/setup` after step 6, or call the endpoint directly:

```bash
curl -X POST http://localhost:8080/api/auth/v1/bootstrap \
  -H "Content-Type: application/json" \
  -d '{"strongRoomSecretKey":"dev-bootstrap-key-change-me","email":"admin@example.com","password":"Str0ng!Passw0rd"}'
```

This works exactly once. After that the endpoint refuses further calls, and more administrators are created from inside
the admin area. The endpoint is rate limited to 5 calls per minute per client address.

### 6. Run the frontend

```bash
cd frontend
npm install
cp .env.example .env          # on Windows: copy .env.example .env
npm run dev
```

Open `http://localhost:5173`. The dev server uses a fixed port because the backend's `FRONTEND_URL` must match it. The
interface calls the API at `http://localhost:8080` unless `VITE_API_URL` in `frontend/.env` says otherwise.

### A five-minute tour

1. Create the first administrator on `/setup`, then sign in.
2. In a second browser window, register two customers on `/register`, and open an account for each.
3. As the administrator, open the first customer, and deposit funds into their account.
4. As that customer, send money to the other customer's account number. Watch the pipeline panel complete, step by step.
5. In the second customer's window, watch the toast, the unread badge and the event stream update the instant the
   transfer posts.
6. As the administrator, open System and watch the outbox counts.

### Tests

```bash
cd backend && ./mvnw test
cd frontend && npm test
```

The backend has 9 tests (5 for the rate-limit service, 3 for the user service and 1 that starts the application), and
all of them pass (`./mvnw test`: `Tests run: 9, Failures: 0, Errors: 0, Skipped: 0`). The frontend has 26 unit tests in
7 files (token refresh, money, dates, validation, JWT reading, ledger labels and live-event parsing), and all of them
pass.

### Troubleshooting

| Symptom                                                                                                      | Likely cause and fix                                                                                                                                                                                                                                                                                |
|--------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| The backend does not start                                                                                   | Check that MySQL is running and the `.env` values are right. A stopped Redis or Kafka does not stop the server from starting: Kafka only delays event publishing, and Redis only blocks the five rate-limited endpoints (see the next rows)                                                         |
| Kafka is not ready right after `docker compose up`                                                           | Give it a few seconds, then check `docker logs local-kafka`. Payments do not depend on it, and pending events publish once it is ready                                                                                                                                                              |
| `Access denied` or `Unknown database` from MySQL                                                             | MySQL is not running, the `strongroom` database does not exist, or `DB_USERNAME` and `DB_PASSWORD` do not match a user with access to it                                                                                                                                                            |
| The backend fails when signing or reading tokens                                                             | `JWT_SIGNINGKEY` must be valid Base64 that decodes to at least 32 bytes. Generate one with `openssl rand -base64 32`                                                                                                                                                                                |
| The browser shows a CORS error, or the live event stream stays on reconnecting                               | `FRONTEND_URL` does not match the frontend origin exactly. Use the scheme, host and port with no trailing slash (for example `http://localhost:5173`), then restart the backend                                                                                                                     |
| The server is running but nobody can sign in, and login, refresh, register, logout or bootstrap return `503` | Redis is down. The response message is "The service is temporarily unavailable. Please try again shortly." By design, these endpoints refuse to run without their rate limiter, while the server itself keeps running. Run `docker compose up -d`, and sign-in works again as soon as Redis is back |
| `429 Too Many Requests` while testing                                                                        | A rate limit was hit. Wait for the number of seconds in the `Retry-After` header. Redis only holds rate-limit counters, so in development `docker exec redis-server redis-cli FLUSHALL` clears them                                                                                                 |
| `npm run dev` refuses to start on port 5173                                                                  | The port is in use. The dev server fails instead of picking another port, because `FRONTEND_URL` must match. Free the port, or change it in both `vite.config.ts` and `FRONTEND_URL`                                                                                                                |
| `./mvnw` is not recognised on Windows                                                                        | Use `mvnw.cmd spring-boot:run`                                                                                                                                                                                                                                                                      |

## How a transfer is processed

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant A as API
    participant D as MySQL
    C->>A: POST /transfer with Idempotency-Key
    A->>D: Begin transaction
    A->>D: Look up the key
    alt key already used
        A-->>C: Original result, or 409 if the details differ
    else new key
        A->>D: Lock both accounts in id order
        A->>D: Re-check user and account status under the lock
        A->>D: Atomic debit with a balance check, then credit
        A->>D: Insert transfer, two ledger rows and the outbox event
        A->>D: Commit
        A-->>C: 200 with the transfer
    end
```

1. **Validate.** The idempotency key must be a UUID, the amount must be positive with at most two decimals, and the
   sender account must belong to the caller. Anyone else's account looks like a missing resource.
2. **Look up the key.** A known key returns the stored result when sender, receiver and amount match, and `409` when
   they differ.
3. **Lock.** Both account rows are locked in ascending id order, so two opposite transfers can never wait on each other.
4. **Re-check under the lock.** The customer's enabled flag and both account statuses are read with locking queries, so
   an administrator blocking an account a moment ago is respected.
5. **Move the money.** The debit is a single SQL statement that only succeeds if the balance covers it, and the credit
   is a single statement too. Neither depends on an object loaded earlier.
6. **Record.** The transfer row, a debit entry, a credit entry and the outbox event are written in the same transaction.

```mermaid
flowchart TD
    A["Request with Idempotency-Key"] --> B{"Key seen before?"}
    B -- "No" --> C["Lock accounts, post, commit"]
    B -- "Yes" --> D{"Same sender, receiver and amount?"}
    D -- "Yes" --> E["Return the original result"]
    D -- "No" --> F["409 Conflict"]
    C --> G{"Unique constraint on the key violated?"}
    G -- "Yes, a concurrent twin won" --> H["Roll back and return the winner's result"]
    G -- "No" --> I["Return the new result"]
```

The unique constraint is the last line of defence. Under MySQL's default isolation level a plain read can use an older
snapshot, so the database constraint, not the application check, decides when two identical requests arrive together.

## The bug that testing found

Early on, every sequential test passed. A parallel stress test then found a real money bug:

| After the first stress run      | Value      |
|---------------------------------|------------|
| Total of all balances           | 59,402.00  |
| Total of all deposits           | 15,270.00  |
| One account's balance           | 10,583.00  |
| The same account's ledger total | −68,198.00 |

About 44,000 had appeared from nowhere, and the ledger said one account had been overdrawn. The ledger was right, and
the balance column was wrong.

**Cause.** Concurrent transfers computed new balances from account state read before the lock was taken, so one
transaction could overwrite another's update. It only shows under parallel load, which is why sequential tests missed
it.

**What did not work.** Refreshing the loaded accounts after taking the lock did not remove the drift in testing.

**The fix.** Balances are no longer calculated in Java. The database applies them in single atomic statements, the debit
only when the balance covers it, while the row locks keep ordering predictable. Status and enabled checks inside the
transaction also moved to locking reads.

**Proof.** After resetting the database, three cycles of 70 parallel transfers (35 opposite pairs each) all succeeded,
and both reconciliation checks came back clean. The queries are below, and they work on any state of the database:

```sql
-- Every account balance must equal the sum of its ledger entries. Expect zero rows.
SELECT a.id,
       a.account_number,
       a.balance,
       COALESCE(SUM(CASE
                        WHEN l.entry_type = 'CREDIT' THEN l.amount
                        WHEN l.entry_type = 'DEBIT' THEN -l.amount END), 0) AS ledger_balance
FROM accounts a
         LEFT JOIN ledger l ON l.account_id = a.id
GROUP BY a.id, a.account_number, a.balance
HAVING a.balance <> ledger_balance;

-- Transfers only move money, so total balances must equal total deposits.
SELECT (SELECT COALESCE(SUM(balance), 0) FROM accounts) AS total_balances,
       (SELECT COALESCE(SUM(amount), 0) FROM deposits)  AS total_deposits;
```

Result: 210 of 210 transfers succeeded, the first query returned no rows, and both totals were 100,000.00. I repeated
the run after the final locking changes, and again on the release code during the lock-down: 210 of 210 succeeded, the
first query returned no rows, and both totals were 140,000.00, and once more on the final code after the Redis timeout
change.

## Authentication

```mermaid
stateDiagram-v2
    [*] --> Active: login creates a token family
    Active --> Rotated: refresh issues a new token and revokes the old one
    Rotated --> Active
    Rotated --> FamilyRevoked: an old token is presented again
    Active --> FamilyRevoked: logout
    FamilyRevoked --> [*]
```

- **Access tokens** are signed JWTs (HMAC SHA-256) carrying the user ID as the subject, the role, the issuer and the
  expiry. Their lifetime comes from `JWT_EXPIRATION`.
- **Refresh tokens** are random 32-byte values. Only a SHA-256 hash is stored, and the raw value is never written to the
  database.
- **Rotation.** Every refresh issues a new token and revokes the old one inside the same family.
- **Theft detection.** Presenting an already-used token revokes the whole family and returns `401`, so a stolen copy and
  the real session cannot both survive.
- **Passwords** are hashed with BCrypt and must be 8 to 72 characters with a digit, a lowercase letter, an uppercase
  letter and a symbol.
- **Login errors** are deliberately vague. A wrong password, an unknown email and a disabled account all return the same
  message.
- **Rate limits** per client IP over a 60-second window, enforced with Redis: login 5, refresh 10, register 5, logout 5,
  bootstrap 5. If Redis is down these endpoints return `503` instead of silently skipping the limit, and the server
  itself keeps running.

## Authorization and account lifecycle

| Role     | Can do                                                                                                                   |
|----------|--------------------------------------------------------------------------------------------------------------------------|
| Customer | Open accounts, send money from their own accounts, read their own ledger and notifications                               |
| Admin    | Enable or disable customers, block, activate or close accounts, deposit funds, create administrators, read outbox counts |

Customers cannot call admin endpoints and administrators cannot call customer endpoints. Both get `403`.

Account status moves between `ACTIVE` and `BLOCKED` as often as needed, and either can become `CLOSED`. A closed account
can never be reopened or blocked. Only active accounts can send or receive money. The code does not check the balance
when an account is closed, so a closed account can keep its funds, and nothing in the application can move them out
afterwards.

A customer's own accounts are looked up through their token, not through an ID in the URL, so there is no way to ask for
someone else's account. Where an ID or account number is accepted, someone else's resource returns `404`, the same as a
missing one.

## Real-time notifications

```mermaid
flowchart LR
    TX["Transfer or deposit<br/>transaction"] -->|"same commit"| OB[("outbox table")]
    OB -->|"publisher, every 5 s"| T{{"strongroom.financial.<br/>transaction.completed"}}
    T --> CON["Consumer"]
    CON -->|"unique per user, reference, type"| N[("notifications table")]
    CON --> WS["WebSocket<br/>/user/queue/notifications"]
    CON -.->|"failures after 3 retries"| DLT{{"dead-letter topic"}}
    WS --> B["Browser: toast, badge, event stream"]
```

- The outbox row is committed with the money movement, so a crash after the commit cannot lose the event.
- The publisher polls pending rows about every five seconds, oldest first and up to 50 at a time, and marks each one
  published after Kafka acknowledges it. This is at-least-once delivery, so a crash between publishing and marking can
  send an event twice.
- The consumer makes that safe. A unique constraint on user, reference and notification type means a duplicate event
  creates no duplicate notification.
- A malformed event is not retried. Other failures are retried three times, two seconds apart, and then moved to the
  dead-letter topic.
- The WebSocket push is best effort. If it is missed, the notification is still in MySQL and appears on the next load.
- The socket accepts connections only with a valid access token, and each user can only subscribe to their own queue.

## Frontend

The interface is called **Ledger Room**: a linen ground, carbon side panels, monospace type, and one green accent. The
side panels show what the backend is actually doing.

- **Event stream.** History from REST plus live WebSocket events, each with its date and time, and a Today or Yesterday
  tag for recent ones.
- **Transfer pipeline.** Five steps: validate, send, post entry, update balance and notify. Each one completes from real
  signals. The last one turns green only when the matching WebSocket event arrives.
- **Silent session handling.** The access token lives in memory. A refresh token in `sessionStorage` restores the
  session after a reload, and the token renews itself shortly before it expires.
- **Single-flight refresh.** Because refresh tokens rotate, replaying one counts as theft. When several requests fail
  together, the client sends exactly one refresh and shares the result.
- **Safe retries.** The transfer screen generates one idempotency key per transfer intent. A retry after a network
  failure reuses it, and a changed amount or recipient gets a new one.
- **Admin console.** Customers, customer detail with account controls and a deposit form, administrator creation and
  system status.

## Data model

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : owns
    USERS ||--o{ REFRESHTOKENFAMILY : has
    REFRESHTOKENFAMILY ||--o{ REFRESHTOKEN : contains
    USERS ||--o{ NOTIFICATIONS : receives
    ACCOUNTS ||--o{ TRANSFERS : "sends"
    ACCOUNTS ||--o{ TRANSFERS : "receives"
    ACCOUNTS ||--o{ DEPOSITS : "is funded by"
    ACCOUNTS ||--o{ LEDGER : records
    TRANSFERS ||--o{ LEDGER : "writes two"
    DEPOSITS ||--o| LEDGER : "writes one"

    USERS {
        bigint id PK
        string email UK
        string password_hash
        enum role
        boolean enabled
    }
    ACCOUNTS {
        bigint id PK
        string account_number UK
        bigint user_id FK
        decimal balance
        enum status
        datetime created_at
    }
    TRANSFERS {
        bigint id PK
        bigint sender_account_id FK
        bigint receiver_account_id FK
        decimal amount
        string idempotency_key UK
        datetime created_at
    }
    DEPOSITS {
        bigint id PK
        bigint account_id FK
        decimal amount
        string funding_reference
        string idempotency_key UK
        datetime created_at
    }
    LEDGER {
        bigint id PK
        bigint account_id FK
        bigint transfer_id FK
        bigint deposit_id FK
        enum entry_type
        decimal amount
        datetime created_at
    }
    OUTBOX {
        bigint id PK
        bigint transaction_id
        enum event_type
        text payload
        datetime created_at
        datetime published_at
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        bigint transfer_id
        enum type
        string message
        boolean is_read
        datetime created_at
    }
    REFRESHTOKENFAMILY {
        bigint id PK
        bigint user_id FK
        datetime created_at
        datetime revoked_at
    }
    REFRESHTOKEN {
        bigint id PK
        bigint family_id FK
        bigint user_id FK
        string token_hash UK
        datetime expires_at
        datetime revoked_at
    }
```

Notes on the model:

- Account numbers look like `SR` followed by 12 random digits, and are unique.
- Money columns are decimals with two places, never floating point.
- A database check constraint requires each ledger row to belong to exactly one parent, a transfer or a deposit, and the
  application never updates a ledger row once written.
- `notifications.transfer_id` holds the reference ID. For deposit notifications it holds the deposit ID, and the API
  exposes it as `referenceId`.
- A separate one-row `bootstrap` table records whether the first administrator can still be created.

## API overview

The full reference, with request and response bodies and every status code, is in [`docs/API.md`](docs/API.md). All
errors share one shape: `{ "status": 409, "error": "Conflict", "message": "..." }`. Validation messages arrive as
`field:message`.

### Public

| Method and path               | Purpose                                       |
|-------------------------------|-----------------------------------------------|
| `POST /api/auth/v1/register`  | Create a customer                             |
| `POST /api/auth/v1/login`     | Returns email, access token and refresh token |
| `POST /api/auth/v1/refresh`   | Rotates the refresh token                     |
| `POST /api/auth/v1/logout`    | Revokes the session's token family            |
| `POST /api/auth/v1/bootstrap` | One-time creation of the first administrator  |
| `GET /api/health`             | Liveness check                                |

### Customer (role `CUSTOMER`)

| Method and path                                     | Purpose                                         |
|-----------------------------------------------------|-------------------------------------------------|
| `GET /api/customer/v1/me`                           | Own profile                                     |
| `GET`, `POST /api/customer/v1/accounts`             | List own accounts (paged), open an account      |
| `POST /api/customer/v1/transfer`                    | Send money (needs the `Idempotency-Key` header) |
| `GET /api/customer/v1/transactions`                 | Ledger across all own accounts (paged)          |
| `GET /api/customer/v1/transactions/{accountNumber}` | Ledger for one own account (paged)              |
| `GET /api/customer/v1/notifications`                | Notifications (paged)                           |
| `PATCH /api/customer/v1/notifications/{id}/read`    | Mark one as read                                |

### Admin (role `ADMIN`)

| Method and path                                    | Purpose                                            |
|----------------------------------------------------|----------------------------------------------------|
| `GET /api/admin/v1/customers`                      | Customers (paged)                                  |
| `GET /api/admin/v1/customers/{userId}/accounts`    | A customer's accounts (paged)                      |
| `PATCH /api/admin/v1/customers/{userId}/status`    | Enable or disable a customer                       |
| `PATCH /api/admin/v1/accounts/{accountId}/status`  | Set `ACTIVE`, `BLOCKED` or `CLOSED`                |
| `POST /api/admin/v1/accounts/{accountId}/deposits` | Deposit funds (needs the `Idempotency-Key` header) |
| `POST /api/admin/v1/admins`                        | Create another administrator                       |
| `GET /api/admin/v1/event/stats`                    | Published and pending outbox counts                |

### WebSocket

Connect to `ws://localhost:8080/ws` and send `Authorization: Bearer <access token>` in the STOMP `CONNECT` frame.
Subscribe to `/user/queue/notifications`.

Paged endpoints take `page` and `size` (default 20, maximum 100) and return a Spring page object.

## Security model

| Concern              | Approach                                                                                    |
|----------------------|---------------------------------------------------------------------------------------------|
| Passwords            | BCrypt, with a strength rule enforced on registration, bootstrap and administrator creation |
| Sessions             | Short-lived JWT plus hashed, rotating refresh tokens with family revocation                 |
| Authorization        | Roles on every route, and ownership derived from the token, never from client input         |
| Resource concealment | Someone else's resource returns `404`, so IDs reveal nothing                                |
| Brute force          | Redis rate limits on login, refresh, register, logout and bootstrap                         |
| Input                | Bean validation on every request body, and a typed error for malformed JSON and wrong types |
| Cross-origin         | An explicit allow-list: one origin, named methods and named headers                         |
| Error output         | One error shape, with generic messages for server and parsing errors                        |
| Secrets              | Everything sensitive comes from environment variables, with `.env` ignored by git           |

## Verification

The backend was tested end to end against real MySQL, Kafka and Redis, in twelve phases, using scripted requests,
database inspection and a parallel load script. The scripts themselves are not part of this repository. What was
checked, and every result, is recorded in [`docs/VERIFICATION.md`](docs/VERIFICATION.md), which lists all 142 numbered
checks with their expected results.

| Phase                           | Covered                                                                                                                                                    | Checks |
|---------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| 1. Bootstrap and authentication | One-time bootstrap, wrong or missing key, login errors, malformed and expired tokens, role separation                                                      | 15     |
| 2. Refresh lifecycle            | Rotation, reuse detection, malformed and missing tokens, refresh after logout, disabled user, new family on login, hashes only in the database             | 8      |
| 3. Customers                    | Registration validation, duplicates, own profile, admin enable and disable, role separation                                                                | 14     |
| 4. Admin creation               | Creating administrators, duplicates, permissions, bootstrap staying disabled                                                                               | 6      |
| 5. Accounts and deposits        | Ownership, unique account numbers, deposit rules, idempotency, concurrent identical deposits, full rollback on failure, ledger and outbox rows per deposit | 26     |
| 6. Transfers                    | Balances, insufficient funds, ownership, inactive accounts, idempotency, concurrent overspend, opposite concurrent transfers, ledger reconciliation        | 19     |
| 7. History                      | Paging, size limits, ordering                                                                                                                              | 6      |
| 8. Kafka and outbox             | Event creation, publishing, broker outage and recovery for transfers and deposits                                                                          | 9      |
| 9. Notifications                | Both parties notified, paging, mark as read, ownership, duplicate event handling                                                                           | 13     |
| 10. WebSocket                   | Authentication, destination restrictions, per-user isolation, reconnect                                                                                    | 8      |
| 11. Rate limiting               | Limits, window expiry, Redis outage behaviour                                                                                                              | 11     |
| 12. Stability                   | Restart, bootstrap state, publisher resume, log review                                                                                                     | 7      |

Re-runs after fixes: the missing-header response, notification not-found cases, zero-amount transfers, the overspend and
opposite-transfer concurrency tests, the dead-letter path with a poison message, unknown URLs, and both Kafka outage
tests. The bootstrap rate limit was added after the numbered checks and was checked by hand. Before release I also
repeated the role walk-through through the interface, the forbidden actions through the API, and the three-cycle stress
run on the final code. All passed.

### Behaviour under failure

| Situation                                 | What happens                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
|-------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Kafka stops while the app runs            | Transfers and deposits still commit. Outbox rows stay pending and publish once Kafka returns (80 published and 0 pending after recovery in the test)                                                                                                                                                                                                                                                                                                                     |
| Redis stops                               | The server keeps running. All five rate-limited endpoints (login, refresh, register, logout and bootstrap) return `503`, and work again when Redis returns. The screen shows "The service is temporarily unavailable. Please try again shortly." Login, refresh and register are numbered checks, and logout and bootstrap were checked by hand. Redis calls time out after 2 seconds, so requests fail quickly instead of hanging. Money endpoints are not rate limited |
| Redis is down when the user signs out     | The logout request returns `503` quickly, because the Redis timeouts are set to 2 seconds. The interface still signs the user out on that device and clears the stored tokens, but the server could not revoke the session, so its refresh token stays valid until it expires                                                                                                                                                                                            |
| Client retries with the same key          | The original result comes back, with no second movement                                                                                                                                                                                                                                                                                                                                                                                                                  |
| Two identical requests at once            | One transfer, and both callers receive it                                                                                                                                                                                                                                                                                                                                                                                                                                |
| A duplicate event on the topic            | No duplicate notification                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| A malformed event on the topic            | It lands on the dead-letter topic                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| The app restarts                          | Bootstrap stays disabled, the administrator remains, pending events publish                                                                                                                                                                                                                                                                                                                                                                                              |
| Kafka is down when the application starts | The application starts normally, and events wait in the outbox                                                                                                                                                                                                                                                                                                                                                                                                           |
| Redis is down when the application starts | The application starts and runs, but the five rate-limited endpoints return `503` until Redis returns                                                                                                                                                                                                                                                                                                                                                                    |
| MySQL stops                               | Not tested                                                                                                                                                                                                                                                                                                                                                                                                                                                               |

### Try the guarantees yourself (5 minutes)

You need two customer accounts with funds and an access token for the sender (see the tour above). On Windows PowerShell
use `curl.exe`, or run these in Git Bash. Replace the placeholders in angle brackets. The checks below need only `curl`,
the admin console and a SQL client.

**1. Replay a transfer.** Send the same request twice with one key. Both calls return the same `transferId`, and the
sender is debited once.

```bash
KEY=$(uuidgen)   # any UUID works
curl -s -X POST http://localhost:8080/api/customer/v1/transfer \
  -H "Authorization: Bearer <TOKEN>" -H "Idempotency-Key: $KEY" -H "Content-Type: application/json" \
  -d '{"senderAccountNumber":"<SENDER>","receiverAccountNumber":"<RECEIVER>","amount":10.00}'
# run the same command again: the same transferId comes back
```

**2. Reuse the key with a different amount.** Expect `409 Conflict` and no money moved.

```bash
curl -s -X POST http://localhost:8080/api/customer/v1/transfer \
  -H "Authorization: Bearer <TOKEN>" -H "Idempotency-Key: $KEY" -H "Content-Type: application/json" \
  -d '{"senderAccountNumber":"<SENDER>","receiverAccountNumber":"<RECEIVER>","amount":99.00}'
```

**3. Check that the books balance.** After any session of transfers, run the two reconciliation queries
from [The bug that testing found](#the-bug-that-testing-found) against the `strongroom` database. The first returns no
rows, and in the second the two totals are equal. The recorded parallel runs, including the final one, are in [
`docs/VERIFICATION.md`](docs/VERIFICATION.md#stress-test-runs).

**4. Survive a Kafka outage.** Stop Kafka, make a transfer, and watch the pending count rise on the admin System page (
or `GET /api/admin/v1/event/stats`). The transfer still succeeded. Start Kafka again and the pending count returns to
zero within a few seconds.

```bash
docker stop local-kafka
# make a transfer, then check: pending goes up
docker start local-kafka
# a few seconds later: pending is back to 0
```

## Known limitations

- **Logout is best effort.** The interface always signs the user out on the device and clears the stored tokens, even if
  the server could not be reached (for example while Redis is down and logout returns `503`). In that case the refresh
  token is not revoked on the server and stays valid until it expires. A retry queue or a server-side retry would close
  the gap.
- **Schema management.** Hibernate creates the schema with `ddl-auto: update`. There are no migrations.
- **Single publisher.** One outbox publisher is assumed. Two instances would publish some events twice, which the
  consumer tolerates, but it would be wasteful.
- **One partition.** The topic has one partition and the consumer group one consumer.
- **WebSocket token.** The token is checked when the connection opens, not on every frame.
- **Rate limiting scope.** Five authentication endpoints are limited (login, refresh, register, logout and bootstrap),
  keyed by the client address, so users behind one proxy share a limit. Money endpoints are not rate limited.
- **Bootstrap key comparison.** The bootstrap key is compared with a plain string comparison, not a constant-time one.
  The rate limit makes timing attacks impractical, but it is worth fixing.
- **No audit trail.** Administrator actions (who blocked an account, disabled a customer or created an administrator,
  and when) are not recorded anywhere.
- **No transfer limits.** The only rules on an amount are that it is positive with at most two decimals (and at most 17
  integer digits). There are no daily caps or maximums.
- **Closing an account with a balance.** The code allows it. The funds stay on the closed account, and nothing can move
  them afterwards.
- **Transfers to yourself.** A transfer from an account to the same account is rejected (`400`, covered by check T5). A
  transfer between two accounts owned by one customer is allowed by the code, and no numbered check covers it.
- **One currency.** Amounts are in a single currency, shown as INR. There is no conversion.
- **No account recovery or alerts.** There is no email verification, password reset or multi-factor authentication, and
  no email or SMS notifications. In-app and WebSocket notifications are the only channel.
- **Admin visibility.** There is no endpoint that lists administrators, all accounts or all transactions, and none that
  fetches a single customer.
- **Ledger immutability.** It is enforced in the application layer, not with database privileges.
- **Timestamps.** Dates carry no timezone.
- **Browser storage.** The refresh token is kept in `sessionStorage` because the API returns it in the response body. An
  httpOnly cookie would reduce the cost of a cross-site scripting bug.
- **Test coverage.** Automated tests are limited: a few backend unit tests, and 26 frontend unit tests for logic such as
  token refresh, money and date handling. The end-to-end and concurrency checks were run by hand with scripts that are
  not in the repository, and their results are recorded, not wired into a pipeline.

## Design decisions and what they cost

| Decision                                                        | Why                                                                                                               | Cost                                                                                                             |
|-----------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------|
| Row locks and atomic SQL updates together                       | The locks give a predictable order, and the atomic statements guarantee the arithmetic even if an object is stale | Some contention on hot accounts                                                                                  |
| Idempotency key stored on the transfer with a unique constraint | The database settles races that application checks cannot                                                         | No key expiry, and mismatch detection compares fields instead of a stored request hash                           |
| Transactional outbox instead of publishing inside the request   | An event can never be lost to a crash, and Kafka outages do not block payments                                    | Notifications arrive up to a few seconds later, and delivery is at-least-once                                    |
| MySQL as the source of truth for notifications                  | A missed WebSocket push loses nothing                                                                             | Live updates can lag behind the database                                                                         |
| `404` for someone else's resource                               | IDs reveal nothing about other customers                                                                          | Slightly harder to debug a mistaken ID                                                                           |
| Opaque refresh tokens with family revocation                    | Sessions can be revoked and theft is detected                                                                     | A database lookup on every refresh                                                                               |
| Rate limits that fail closed                                    | A Redis outage cannot be used to skip the limit                                                                   | Login, refresh, register, logout and bootstrap return `503` while Redis is down, though the server keeps running |
| Locking reads for status checks inside the transaction          | A plain read can use an older snapshot under MySQL's default isolation                                            | Slightly more locking per transfer                                                                               |

## What I would do differently

- **Use database migrations from day one**, with a tool like Flyway, instead of letting Hibernate update the schema.
- **Compute balances in the database from the start.** The stress test cost me a first attempt at a fix. Atomic updates
  would have avoided it.
- **Run the concurrency checks in CI** with Testcontainers, so the proof is repeatable by anyone, not a recorded manual
  run.
- **Add a reconciliation job** that compares balances to the ledger on a schedule and raises an alert.
- **Enforce ledger immutability in the database** with privileges or triggers, not just in the application.
- **Record administrator actions** in an audit table.
- **Store a hash of each request next to its idempotency key**, and expire old keys.
- **Add observability**: metrics, trace IDs through the outbox and consumer, and dashboards for lag and pending events.
- **Make the outbox publisher safe to run in several instances**, using `SELECT ... FOR UPDATE SKIP LOCKED`.
- **Move the refresh token into an httpOnly cookie.**

## Roadmap

See [`V2-ideas.md`](V2-ideas.md) for the full list. The short version:

- [ ] Flyway migrations
- [ ] Testcontainers concurrency and integration tests in CI
- [ ] Scheduled reconciliation with alerts
- [ ] Audit trail for administrator actions
- [ ] Metrics and tracing
- [ ] Multi-instance outbox publisher
- [ ] Admin views for all accounts and transactions
- [ ] Multi-currency accounts

## Author

T.M. Abdul Rasheed : backend-focused software engineer.

GitHub: [
T.M.Abdul Rasheed](https://github.com/abdulrasheedtm-dev) · Email: abdulrasheedtm.dev@gmail.com
