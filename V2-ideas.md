# Version 2 ideas

Ideas only. None of these are promised. Version 1 is locked, and only bug fixes go into it. Each item says why it matters.

## Reliability and operations

- **Flyway migrations.** The schema is currently created by Hibernate. Migrations make changes reviewable and repeatable.
- **Automated concurrency and integration tests in CI.** Use Testcontainers for MySQL, Kafka and Redis, and run the stress test and both reconciliation queries on every change.
- **Scheduled reconciliation.** A job that compares every balance to its ledger and raises an alert, instead of relying on a manual query.
- **A house account for true double entry.** Admin deposits currently write one credit with no matching entry. Post each deposit as a debit on a bank-side house account and a credit on the customer, so every movement is balanced and the whole ledger sums to zero.
- **Observability.** Metrics for outbox lag and pending events, trace IDs that follow a request through the outbox and consumer, and a dashboard.
- **A multi-instance outbox publisher.** Read pending rows with `SELECT ... FOR UPDATE SKIP LOCKED`, so several instances can run without publishing twice.
- **More Kafka partitions.** Key events by account so ordering per account holds while the consumer group scales.

## Security and compliance

- **An audit trail.** Record who did what and when for every administrator action.
- **A constant-time bootstrap key comparison.**
- **Refresh tokens in an httpOnly cookie**, so a cross-site scripting bug cannot read them.
- **Ledger immutability in the database**, through privileges or triggers, not only in the application.
- **Idempotency improvements.** Store a hash of each request next to its key, and expire old keys.
- **Reliable logout.** Today the interface signs the user out even when the server could not revoke the session (for example while Redis is down). Queue the revocation and retry it, or keep a short denylist, so the refresh token cannot outlive a logout.
- **Password reset, email verification and multi-factor authentication.**
- **Rate limits on money endpoints**, keyed by user as well as by address.

## Product

- **Transfer limits and daily caps**, and a rule for closing an account that still holds a balance.
- **Multi-currency accounts.**
- **Statements and CSV export.**
- **Scheduled and recurring transfers.**
- **Email or SMS alerts** alongside in-app notifications.
- **Admin views** for all accounts and transactions, an admin list, and a get-customer endpoint.
- **A dark theme** for the interface.

## Frontend

- **Component and browser-level tests**, for example with Playwright.
- **Server-side paging controls** for the customer and account lists.
