# Strongroom verification record

This file lists every numbered check from the end-to-end test campaign, the stress-test runs, and how the system behaves under failure. It is the evidence behind the claims in the README.

- [How the testing was done](#how-the-testing-was-done)
- [Results at a glance](#results-at-a-glance)
- [Phase 1: Bootstrap and authentication](#phase-1-bootstrap-and-authentication)
- [Phase 2: Refresh token lifecycle](#phase-2-refresh-token-lifecycle)
- [Phase 3: Customer registration and administration](#phase-3-customer-registration-and-administration)
- [Phase 4: Admin creation](#phase-4-admin-creation)
- [Phase 5: Accounts and deposits](#phase-5-accounts-and-deposits)
- [Phase 6: Fund transfers](#phase-6-fund-transfers)
- [Phase 7: Transaction history](#phase-7-transaction-history)
- [Phase 8: Kafka and outbox](#phase-8-kafka-and-outbox)
- [Phase 9: Notifications](#phase-9-notifications)
- [Phase 10: WebSocket](#phase-10-websocket)
- [Phase 11: Redis rate limiting](#phase-11-redis-rate-limiting)
- [Phase 12: Health and stability](#phase-12-health-and-stability)
- [Stress-test runs](#stress-test-runs)
- [Reconciliation queries](#reconciliation-queries)
- [Lock-down walk-through](#lock-down-walk-through)
- [Backend unit tests](#backend-unit-tests)
- [Frontend unit tests](#frontend-unit-tests)
- [Behaviour under failure](#behaviour-under-failure)
- [What was not tested](#what-was-not-tested)

## How the testing was done

| Item | Detail |
|---|---|
| Period | The numbered checks were recorded between November 6 and November 8, 2026. The lock-down walk-through and the final stress run were done on November 16, 2026 |
| Environment | The real application against real MySQL 8.0.44 (running locally), and Kafka and Redis in Docker. Java 21, Spring Boot 4.1.0, Node.js 24.18.0, on Windows |
| Method | Scripted HTTP requests, direct database inspection, a STOMP client for the WebSocket, and a parallel load script. The scripts are not included in the repository, so this file records what each check was and what it found |
| Database checks | After money-moving checks, the transfer, deposit, ledger and outbox rows were inspected, and the two [reconciliation queries](#reconciliation-queries) were run |

## Results at a glance

| Phase | Checks | Result |
|---|---|---|
| 1. Bootstrap and authentication | 15 | All pass |
| 2. Refresh token lifecycle | 8 | All pass (two changed after review, see notes) |
| 3. Customer registration and administration | 14 | All pass |
| 4. Admin creation | 6 | All pass |
| 5. Accounts and deposits | 26 | All pass (one changed after review) |
| 6. Fund transfers | 19 | All pass (four re-run after review) |
| 7. Transaction history | 6 | All pass |
| 8. Kafka and outbox | 9 | All pass (two re-run to test a running application) |
| 9. Notifications | 13 | All pass (two changed after review) |
| 10. WebSocket | 8 | All pass |
| 11. Redis rate limiting | 11 | All pass |
| 12. Health and stability | 7 | All pass |
| **Total** | **142** | **All pass** |

Items marked "after review" had a first result that exposed a problem. The problem was fixed and the check was run again. Each is described in the notes of its phase.

## Phase 1: Bootstrap and authentication

| ID | Check | Expected result |
|---|---|---|
| B1 | Create the initial admin with the correct bootstrap key | `201`, one `ADMIN` created, bootstrap disabled |
| B2 | Bootstrap with an incorrect secret | `400`, no new user |
| B3 | Bootstrap without a secret | `400` validation error |
| B4 | Bootstrap again after success | `400`, no new user |
| B5 | Admin logs in with correct credentials | `200` with access and refresh tokens |
| B6 | Admin opens the admin customer list | `200` |
| B7 | Admin calls the customer-only `/me` | `403` |
| B8 | Login with a wrong password | `401` |
| B9 | Login with an unknown email | `401`, same message as B8 |
| B10 | Login with missing email or password | `400` |
| B11 | Login with a malformed email | `400` |
| B12 | Protected endpoint without a token | `401` |
| B13 | Protected endpoint with a malformed token | `401` |
| B14 | Protected endpoint with an expired token | `401` |
| B15 | Admin endpoint with a customer token | `403` |

## Phase 2: Refresh token lifecycle

| ID | Check | Expected result |
|---|---|---|
| R1 | Refresh with a valid refresh token | `200` with a new refresh token |
| R2 | Reuse the old refresh token | `401`, family revoked |
| R3 | Use the replacement token after reuse detection | `401` |
| R4 | Refresh with a malformed token | `400` |
| R5 | Refresh with a missing token | `400` |
| R6 | Refresh after logout | `401` |
| R7 | Refresh token of a disabled user | Rejected (now `403`) |
| R8 | New login after family revocation | `200`, a new token family |

Database verification: raw refresh tokens are never stored, stored values are hashes, rotation revokes the previous token, reuse revokes the whole family, and a new login creates a separate family. All confirmed.

**Notes.** R3 and R6 first returned `404` because the session error reused the "someone else's resource" mapping. They now return `401`, which is what clients need to trigger a new sign-in. R7 returns `403` with the message `An inactive user cannot gain access.`.

## Phase 3: Customer registration and administration

| ID | Check | Expected result |
|---|---|---|
| C1 | Register a valid customer | `201` |
| C2 | Register a duplicate email | `409` |
| C3 | Register with a missing email | `400` |
| C4 | Register with a malformed email | `400` |
| C5 | Register with a missing password | `400` |
| C6 | Register with whitespace-only fields | `400` |
| C7 | Customer opens `/me` | `200` with the own profile |
| C8 | Customer opens the admin customer list | `403` |
| C9 | Admin lists customers | `200`, the registered customer appears |
| C10 | Admin disables a customer | `204`, enabled becomes false |
| C11 | Disabled customer tries to log in | `401`, the same message as a wrong password |
| C12 | Admin re-enables the customer | `204`, enabled becomes true |
| C13 | Re-enabled customer logs in | `200` |
| C14 | Customer tries to change another customer's status | `403` |

Database verification: the role is `CUSTOMER`, passwords are BCrypt hashes, and status changes persist.

## Phase 4: Admin creation

| ID | Check | Expected result |
|---|---|---|
| A1 | Admin creates another admin with valid details | `201` |
| A2 | Duplicate email | `409` |
| A3 | Missing email or password | `400` |
| A4 | Customer tries to create an admin | `403` |
| A5 | Unauthenticated user tries to create an admin | `401` |
| A6 | The new admin logs in | `200`, role `ADMIN` |

Also confirmed: creating a normal administrator does not reactivate the bootstrap mechanism (`bootstrap_available` stays `0`).

## Phase 5: Accounts and deposits

### Accounts

| ID | Check | Expected result |
|---|---|---|
| AC1 | Create an account for an authenticated customer | `201` |
| AC2 | Create a second account | `201` |
| AC3 | List own accounts | `200` |
| AC4 | Fetch another customer's account | Not possible by design: accounts are looked up from the token, so no other customer's account can be requested |
| AC5 | Access accounts without authentication | `401` |
| AC6 | Use an invalid account ID | Not possible by design: no account ID is accepted in the customer account endpoints |
| AC7 | Operate on a closed or inactive account | Rejected with `400` (verified through the transfer endpoint) |
| AC8 | Account numbers are unique | No duplicates in the generated numbers |

Database verification: ownership, account numbers, opening balances, statuses and customer relationships all correct.

### Admin deposits

| ID | Check | Expected result |
|---|---|---|
| D1 | Admin makes a valid deposit | `201` with the deposit |
| D2 | Customer tries to deposit | `403`, no database change |
| D3 | Unauthenticated deposit | `401`, no database change |
| D4 | Deposit into an account of a disabled customer | Rejected (`403`), no database change |
| D5 | Deposit into an inactive account | Rejected (`400`), no database change |
| D6 | Repeat the deposit with the same key and data | The original response, no additional credit |
| D7 | Same key, different amount | `409`, no additional credit |
| D8 | Same key, different account | `409`, no additional credit |
| D9 | Zero or negative amount | `400`, no database change |
| D10 | Missing or invalid funding reference | `400`, no database change |
| D11 | Missing `Idempotency-Key` header | `400`, no database change |
| D12 | Deposit into a nonexistent account | `404`, no database change |
| D13 | Two concurrent identical requests with one key | One deposit and one balance credit |
| D14 | Another valid deposit with a different key | `201`, a second deposit credited |
| D15 | More than two decimal places | `400`, no database change |
| D16 | Amount beyond the allowed precision | `400`, no database change |
| D17 | Concurrent requests with one key but different accounts | One succeeds, the other gets `409`, no duplicate credit |
| D18 | Force a failure after the balance change and before completion | The whole transaction rolls back, no partial records |

Database verification after each successful deposit: exactly one deposit row per key; the balance rises by exactly the amount; exactly one `CREDIT` ledger entry that references the deposit with the right amount; exactly one `DEPOSIT_COMPLETED` outbox event with the right transaction ID, account number, amount and funding reference.

**Note.** D11 first returned `500` with a stack trace. A handler now returns `400` with the error `Idempotency Key Missing`.

## Phase 6: Fund transfers

| ID | Check | Expected result |
|---|---|---|
| T1 | Valid transfer from A to B | `200` with the transfer |
| T2 | Sender balance after the transfer | Decreased by the amount |
| T3 | Receiver balance after the transfer | Increased by the amount |
| T4 | Insufficient funds | `400`, no balance changes |
| T5 | Transfer to the same account | `400` |
| T6 | Nonexistent receiver | `404` |
| T7 | Nonexistent sender | `404` |
| T8 | Transfer from another customer's account | `404` |
| T9 | Transfer from a disabled account | Rejected (`400`), no balance changes |
| T10 | Zero amount | `400` with a validation message |
| T11 | Negative amount | `400` |
| T12 | Missing idempotency key | `400` |
| T13 | Malformed UUID key | `400` |
| T14 | Same request, same key, same data | The existing result, no second transfer |
| T15 | Same key, different amount | `409` |
| T16 | Same key, different receiver | `409` |
| T17 | Two concurrent transfers that together would overspend | Only the affordable one succeeds |
| T18 | Two concurrent identical requests with one key | One logical transfer |
| T19 | Concurrent transfers A to B and B to A | Both succeed, no deadlock |

Critical SQL verification after the successful transfers: exactly one transfer row; exactly one `DEBIT` and one `CREDIT` ledger entry; both reference the same transfer; the amounts match; sender and receiver balances reconcile; total debit equals total credit. All confirmed.

**Notes.**
- T10 first recorded "Insufficient balance". It was run again and returns `amount:must be greater than 0.00`.
- T12 first returned `500`, and now returns `400`.
- T17 was first run with one idempotency key, which only proved idempotency. It was re-run with different keys against a balance that covered only one: one transfer succeeded and the other returned `Insufficient balance.`.
- T19 was first run with the two transfers four minutes apart. It was re-run with 10 iterations of simultaneous opposite transfers (20 operations): all succeeded, with no deadlock and no errors.

## Phase 7: Transaction history

| ID | Check | Expected result |
|---|---|---|
| H1 | Customer retrieves transaction history | `200` |
| H2 | Page 0, size 20 | Correct pagination |
| H3 | Next page | No duplicates between pages (only one page of data existed) |
| H4 | Page size above 100 | `400` |
| H5 | Negative page number | `400` |
| H6 | Zero or negative page size | `400` |

Ordering was verified as newest first, then highest ID. After review, deposit entries also carry their own timestamp (they first returned a null date).

## Phase 8: Kafka and outbox

| ID | Check | Expected result |
|---|---|---|
| K1 | Complete a transfer | An outbox row is created in the same database transaction |
| K2 | Wait for the publisher | Kafka receives the transfer event |
| K3 | Inspect the published outbox row | `published_at` is filled |
| K4 | Stop Kafka and make a transfer | The transfer commits and the outbox row stays pending |
| K5 | Restart Kafka | The pending event is published |
| K6 | Complete a deposit | A `DEPOSIT_COMPLETED` outbox event is created |
| K7 | The publisher handles the deposit event | The event reaches the shared transaction topic |
| K8 | Stop Kafka and make a deposit | The deposit commits and the outbox row stays pending |
| K9 | Restart Kafka | The pending deposit event is published |

**Note.** K4 and K8 were first marked as passing on the basis that the application could not start with Kafka down, which is not the same thing. They were re-run with Kafka stopped while the application was running: transfers (transactions 49 to 68) and a deposit committed, their outbox rows stayed unpublished, and after Kafka returned the stats endpoint showed 80 published and 0 pending. During the lock-down the author corrected the earlier misreading. Nobody could sign in, but the server itself was running: Redis was stopped, and the rate limiter refuses sign-in, registration and refresh without it. Kafka was not the cause. With Kafka stopped, the application starts and runs normally.

## Phase 9: Notifications

| ID | Check | Expected result |
|---|---|---|
| N1 | Complete a transfer | The sender gets a notification |
| N2 | Complete a transfer | The receiver gets a notification |
| N3 | Retrieve notifications | `200` |
| N4 | Retrieve a notification page | Correct paging and ordering |
| N5 | Mark an unread notification as read | Success |
| N6 | Mark an already-read notification as read | Success, no unwanted change |
| N7 | Mark another customer's notification as read | `404` |
| N8 | Request a nonexistent notification | `404` |
| N9 | Duplicate Kafka event for a transfer | No duplicate notification |
| N10 | Complete a deposit | The customer receives a deposit notification |
| N11 | Retrieve notifications after a deposit | The deposit notification appears |
| N12 | Duplicate Kafka event for a deposit | No duplicate notification |
| N13 | Deposit notification details | Correct amount, account and reference |

Database verification: the unique constraint on user, reference and type, the notification types, the messages and the read flag. All confirmed.

**Note.** N7 and N8 first returned `500` because the generic handler caught the not-found exception. They now return `404`.

## Phase 10: WebSocket

| ID | Check | Expected result |
|---|---|---|
| W1 | Connect to `/ws` with a valid JWT in the STOMP `CONNECT` frame | `CONNECTED` |
| W2 | Connect without a JWT | Rejected |
| W3 | Connect with an invalid JWT | Rejected |
| W4 | Subscribe to `/user/queue/notifications` | Subscription accepted |
| W5 | Subscribe to an unauthorised destination | Rejected (`Invalid destination`) |
| W6 | Receive a notification after a successful transfer | The correct user's notification is delivered |
| W7 | Customer A connected while customer B receives money | Customer A receives nothing |
| W8 | Disconnect and reconnect | The REST notification history is still available |

## Phase 11: Redis rate limiting

| ID | Check | Expected result |
|---|---|---|
| RL1 | Five login requests in the window | Allowed |
| RL2 | A sixth login request | `429` |
| RL3 | Ten refresh requests in the window | Allowed |
| RL4 | An eleventh refresh request | `429` |
| RL5 | Five registration requests in the window | Allowed |
| RL6 | A sixth registration request | `429` |
| RL7 | Wait for the window to expire and retry | Allowed again |
| RL8 | Stop Redis and attempt a login | `503` |
| RL9 | Stop Redis and attempt a refresh | `503` |
| RL10 | Stop Redis and attempt a registration | `503` |
| RL11 | Restore Redis | Requests work again |

The bootstrap endpoint's rate limit (5 per minute) was added after this campaign and was checked by hand. It is not one of the 142 numbered checks. Logout and bootstrap with Redis stopped were also checked by hand: both return `503`, like login, refresh and registration.

**A bug found during the lock-down.** With Redis stopped while the application was running, logout hung for about a minute and sign-in then showed "Your session is not valid. Please sign in again." The likely causes: no Redis timeout was set, so each command waited about 60 seconds, and the rate-limit filter caught only two Redis exception types, so a timed-out command was not turned into a `503`. The exact path to the empty `401` was inferred from the code and not confirmed in the logs. The fix was to set `spring.data.redis.timeout` and `connect-timeout` to 2 seconds and to catch `DataAccessException` in the filter. After the fix, logout and the other four endpoints return `503` quickly with the message "The service is temporarily unavailable. Please try again shortly.", and they work again as soon as Redis returns. All five rate-limited endpoints were re-checked by hand after the fix and behave the same way.

## Phase 12: Health and stability

| ID | Check | Expected result |
|---|---|---|
| S1 | `GET /api/health` without a token | `200` |
| S2 | Restart the application with the existing database | It starts successfully |
| S3 | Bootstrap state after the restart | Still disabled |
| S4 | The existing administrator after the restart | Still present, no duplicate |
| S5 | The publisher after the restart | Pending events are published |
| S6 | Redis after the restart | Rate limiting works |
| S7 | Application logs | No unexplained exceptions |

## Stress-test runs

Each run sent pairs of opposite transfers (A to B and B to A) in parallel. After each run the two reconciliation queries were run.

| Run | What was run | Result |
|---|---|---|
| 1 | Parallel transfers on the first design (balances computed in Java) | **Failed.** Total balances 59,402.00 against total deposits 15,270.00. One account's balance was 10,583.00 while its ledger total was −68,198.00 |
| 2 | Same design with entities refreshed after taking the lock | Did not remove the drift |
| 3 | Atomic balance updates, on a freshly reset database | 20 concurrent transfers all succeeded, and the per-account reconciliation returned no rows |
| 4 | Three cycles of 70 parallel transfers (35 opposite pairs each), on the atomic-update design | 210 of 210 succeeded. The per-account query returned no rows, and total balances equalled total deposits at 100,000.00 |
| 5 | The same three cycles again, after the user and account status checks moved to locking reads (a shared lock on the user row) | 210 of 210 succeeded. Both queries clean, with totals of 100,000.00 |
| 6 | The same three cycles on the release code, during the lock-down (November 16, 2026) | 210 of 210 succeeded, with no errors. The per-account query returned no rows, and total balances equalled total deposits at 140,000.00, a discrepancy of 0.00 |
| 7 | The same three cycles again on the final code, after the Redis timeout and filter change, with Redis and Kafka running (November 21, 2026) | 210 of 210 succeeded, with no errors. The per-account query returned no rows, and total balances equalled total deposits at 140,000.00, a discrepancy of 0.00 |

## Reconciliation queries

These work on any state of the database. Run them after any session of transfers.

```sql
-- 1. Every account balance must equal the sum of its ledger entries. Expect zero rows.
SELECT a.id, a.account_number, a.balance,
  COALESCE(SUM(CASE WHEN l.entry_type='CREDIT' THEN l.amount
                    WHEN l.entry_type='DEBIT' THEN -l.amount END),0) AS ledger_balance
FROM accounts a LEFT JOIN ledger l ON l.account_id = a.id
GROUP BY a.id, a.account_number, a.balance
HAVING a.balance <> ledger_balance;

-- 2. Transfers only move money, so total balances must equal total deposits.
--    Expect ledger_discrepancy to be 0.00.
SELECT (SELECT COALESCE(SUM(balance),0) FROM accounts) AS total_balances,
       (SELECT COALESCE(SUM(amount),0)  FROM deposits) AS total_deposits,
       (SELECT COALESCE(SUM(balance),0) FROM accounts)
         - (SELECT COALESCE(SUM(amount),0) FROM deposits) AS ledger_discrepancy;
```

## Lock-down walk-through

Done on November 16, 2026 against the release code, before tagging version 1.0.0.

### Through the interface

| Role | Task | Result |
|---|---|---|
| Customer | Register on `/register`, sign in and open an account | Pass |
| Customer | Receive a deposit from the administrator, with the toast and the event stream | Pass |
| Customer | Send money to a second customer, with the pipeline finishing and the other window receiving the toast | Pass |
| Customer | Check the ledger and the notifications page, and mark one as read | Pass |
| Administrator | Open a customer, block an account, activate it again and post a deposit | Pass |
| Administrator | Disable a customer, check they cannot sign in, and enable them again | Pass |
| Administrator | Create a second administrator on the Administrators page | Pass |
| Administrator | Open System and check the published and pending counts | Pass |

### Forbidden actions, through the API

| Action | Expected | Result |
|---|---|---|
| Customer token calls an admin endpoint | `403` | `403` |
| Admin token calls `GET /api/customer/v1/me` | `403` | `403` |
| Customer A reads the ledger of customer B's account | `404` | `404` |
| Customer A sends from customer B's account number | `404` | `404`, `Resource not found` |
| Customer A marks one of customer B's notifications as read | `404` | `404` |
| A transfer from a blocked or closed account | `400`, `Sender account is not active` | `400`, `Sender account is not active` |
| A disabled customer signs in | `401` | `401`, `Invalid email or password` |
| A disabled customer's existing token sends money | `403`, `Deactivated users cannot perform transaction` | `403`, `Deactivated users cannot perform transaction` |
| A protected endpoint without a token | `401` | `401` |

### Repository checks

| Check | Result |
|---|---|
| Real database password, signing key and bootstrap key searched for in the whole git history | No commits found for any of the three |
| Searches for the variable names `JWT_SIGNINGKEY`, `STRONGROOM_ADMIN_BOOTSTRAP_KEY` and `jdbc:mysql` | Only commits that refer to the variable names or the local connection string |
| `backend/target`, `frontend/node_modules` and `.env` files tracked by git | None |
| Repository size | 37.44 KiB packed |

## Backend unit tests

Run with `./mvnw test` on 21 November 2026 (`BUILD SUCCESS`): `Tests run: 9, Failures: 0, Errors: 0, Skipped: 0`. That is `RateLimitTest` 5 of 5 (blank key, negative time, zero time, unexpected Redis response, success path), `UserServiceTest` 3 of 3 (successful save, bad request, duplicate email) and `StrongRoomBankApplicationTests` 1 of 1 (the application starts).

## Frontend unit tests

Run with `npm test` on November 16, 2026 (Vitest 5.1.0): 7 test files and 26 tests, all passing.

| File | Tests |
|---|---|
| `src/lib/validation.test.ts` | 3 |
| `src/features/live/parse.test.ts` | 3 |
| `src/lib/jwt.test.ts` | 4 |
| `src/lib/ledger.test.ts` | 3 |
| `src/lib/money.test.ts` | 4 |
| `src/lib/dates.test.ts` | 6 |
| `src/api/http.test.ts` | 3 |

The `http.test.ts` tests cover the single shared token refresh when several calls fail together, ending the session when the refresh token is rejected, and not refreshing after a failed login.

## Behaviour under failure

| Situation | What happens | Evidence |
|---|---|---|
| Kafka stops while the app runs | Transfers and deposits still commit. Outbox rows stay pending and publish when Kafka returns | K4 to K9, and the stats endpoint (80 published, 0 pending after recovery) |
| Kafka is down when the application starts | The application starts normally, and events wait in the outbox | Checked during the lock-down |
| Redis stops | The server keeps running. All five rate-limited endpoints (login, refresh, register, logout and bootstrap) return `503`, and work again when Redis returns. The screen shows "The service is temporarily unavailable. Please try again shortly." Redis calls time out after 2 seconds, so requests fail quickly. Money endpoints are not rate limited | RL8 to RL11 for login, refresh and register. Logout and bootstrap were checked by hand and are not numbered checks |
| Redis is down when the user signs out | Logout returns `503` quickly and the interface goes back to the sign-in screen. The session is not revoked on the server, and the refresh token stays valid until it expires | Checked by hand during the lock-down, not a numbered check |
| Redis is down when the application starts | The application starts and runs, but the five rate-limited endpoints return `503` until Redis returns | Reported by the author during the lock-down, not a numbered check |
| Client retries with the same key | The original result is returned | D6, T14 |
| Two identical requests at once | One movement, and both callers receive it | D13, T18 |
| Opposite transfers at once | Both succeed, with no deadlock | T19, stress runs 4 and 5 |
| A duplicate event on the topic | No duplicate notification | N9, N12 |
| A malformed event on the topic | It lands on the dead-letter topic | Checked with a temporary listener, which is not in the code |
| Application restart | Bootstrap stays disabled, the administrator remains, pending events publish | S2 to S5 |
| A failure after the balance change | The whole transaction rolls back | D18 |

## What was not tested

- MySQL stopping or becoming unreachable while the application runs.
- Multiple application instances, including two outbox publishers at once.
- Load beyond the parallel runs above, and long-running soak tests.
- A transfer between two accounts owned by the same customer (the code allows it, and no numbered check covers it).
- Behaviour with a very large number of customers, accounts or ledger rows.
