# EDLaunch Global — Razorpay course purchases

## Installation
Keep the original private .env, certificate, uploads and private storage. Overlay the updated source.
Use a separate test PostgreSQL schema/database and Razorpay test keys; never mix test and live
checkout rows. Do not delete any Flyway migration history or change V1/V2.
V3__razorpay_checkout.sql creates course_payment with unique student/course, payment ID and order ID.
Use the same JDBC currentSchema as DB_SCHEMA (normally crm); grant the runtime user SELECT/INSERT/UPDATE
on the new table if migrations run with a separate database role.

In the Razorpay Dashboard, select Test Mode and generate API keys. Configure automatic payment
capture in Account & Settings -> Payments Capture. No SDK dependency is needed: the backend
uses HTTPS Spring RestClient and the browser uses official Razorpay Checkout.

Add to the existing backend .env:
```dotenv
RAZORPAY_ENABLED=true
RAZORPAY_KEY_ID=rzp_test_your_key_id
RAZORPAY_KEY_SECRET=your_test_key_secret
RAZORPAY_WEBHOOK_SECRET=your_separate_random_webhook_secret
```
Never include these secrets in frontend code, Git, or logs. Only key ID is returned to Checkout.
Set the same webhook secret in Razorpay Dashboard, subscribe to payment.captured and order.paid,
and specify https://your-backend.example.com/api/v1/payments/razorpay/webhook.
The localhost address is not reachable by Razorpay. For local development the periodic API
reconciler also works without webhooks. For production deploy the public HTTPS webhook and keep
reconciliation enabled as an independent recovery path. Limit webhook request size and rate
at the reverse proxy and allow Razorpay's official webhook traffic; don't rely solely on IP checks.

## HTTP endpoints
- POST /api/v1/student/payments/checkout { "courseId": "<uuid>" }
- POST /api/v1/student/payments/verify { "checkoutId": "<uuid>", "razorpayOrderId": "...", "razorpayPaymentId": "...", "razorpaySignature": "..." }
- POST /api/v1/student/payments/<checkoutId>/status
- POST /api/v1/payments/razorpay/webhook (signed raw JSON; no JWT)

A student JWT is mandatory for all student calls and ownership is checked by UUID.
The service derives the student and discounted INR price from the DB, not from the browser;
the amount is stored in integer paise. The implementation accepts INR 1–1,000,000 inclusive
(application limit, not a statement of the merchant's allowed limits). Partial payments
are disabled. The first checkout fixes the price and reuses its Razorpay order for safe retries.
Do not modify outstanding checkout amounts or delete payment rows when a browser closes.

## Transactions and recovery
- PENDING: no course access; a single reusable provider order is stored. Failed/cancelled attempts
  stay pending (a failed attempt is not proof that a later authorisation cannot occur).
- PROCESSING: derived response while provider reports an authorised payment; wait for capture.
- CONFIRMED: captured order verified (payment ID, order ID, exact amount, currency and no refund).
  Same transaction inserts the existing Orders row and updates course_payment. An exception
  rolls back both local writes. Sales cache invalidation is performed by the existing order
  service after commit. Repeated callbacks, webhooks and status requests return the existing
  result without another purchase. Course deletion is blocked by payment history and FK.
- REVIEW: inconsistent captured/refunded payment or existing entitlement conflict;
  no new checkout or automatic grant. Escalate to support.

Razorpay and PostgreSQL are independent services: no SQL transaction can reverse a capture.
After a successful charge but failed DB commit, webhook + scheduled reconciliation retry the
local transaction. An abandoned unpaid/failed attempt does not insert into crm.orders and
does not need a refund. Never claim a charge was refunded until Razorpay confirms the refund.
If a capture is irrecoverable, investigate the provider transaction and use the Razorpay
Dashboard to issue an appropriate refund, rather than blindly refunding a payment after a
transient database failure. This implementation does not issue automatic post-capture refunds
or revoke courses for refunds issued separately after successful fulfillment. Those require
a deliberate refund/entitlement policy and a separate idempotent compensation workflow.

On schedule, 20 due intents are checked per batch, using row locks and backoff. Old pending
payments are retained and checked less often; do not purge unpaid orders without a documented
provider expiry/retention policy. Run an operations alert on REVIEW and old PENDING rows.
If a provider order creation request fails after the provider creates it but before the
DB commits, that unpaid provider order is unused and never returned to Checkout.
Monitor such unused orders in the provider dashboard.

## Verification commands
Windows:
  mvnw.cmd -Dtest=CoursePaymentServiceTest test
  mvnw.cmd clean package

Use a dedicated test .env/database for full Spring context tests, not a live DB.
The focused tests use mocks, so they do not prove transaction behavior against real PostgreSQL.
Manual test in Razorpay Test Mode:
1. Sign in as student, choose a course, make successful test payment; verify one orders row and
   one CONFIRMED course_payment row, My courses and My orders updated.
2. Close checkout or make a failed test payment, verify no orders row; resume same course and
   confirm that gateway_order_id is unchanged.
3. Complete a payment then close browser before callback; verify webhook/reconciler eventually
   confirms the purchase. Wait for reconciliation if webhook not configured.
4. In an isolated test DB, force the orders insert to fail, verify course_payment remains PENDING
   and no order exists; remove failure, verify reconciliation creates exactly one order.
5. Replay callback/webhook, tamper with signature or course UUID, try another student's
   checkout ID, and check that no unauthorized purchase is created.
6. Check gateway payment states and local SQL; do not move to live keys until all tests pass.

Operator queries (use configured schema):
```sql
SELECT id, course_id, amount_paise, state, gateway_order_id, gateway_payment_id, created_at
FROM crm.course_payment ORDER BY created_at DESC;
SELECT id, gateway_order_id, state, updated_at FROM crm.course_payment
WHERE state = 'REVIEW' OR (state = 'PENDING' AND created_at < now() - interval '1 day');
```

References:
https://razorpay.com/docs/payments/payment-gateway/web-integration/standard/integration-steps/
https://razorpay.com/docs/payments/orders/
https://razorpay.com/docs/payments/payments/capture-settings/

## Isolated PostgreSQL rollback test
With Docker Desktop running, execute:
```cmd
mvnw.cmd -Dtest=CoursePaymentServiceTest,PaymentRollbackIntegrationTest test
```
PaymentRollbackIntegrationTest uses a disposable PostgreSQL Testcontainer, applies V1 and V3,
simulates a captured gateway payment and a database interruption *after* writing an order,
checks that the order insert is rolled back and the payment intent remains pending, then
replays the webhook and checks that exactly one order is committed. Its JDBC order writer
stands in for the real JPA order service. It never accesses your Supabase or Razorpay account.
It is skipped if Docker is unavailable.
