# Tomato Live — Architecture & Design

## System Overview
Tomato Live is a modular Spring Boot 3.x backend designed for reliable order lifecycle management, concurrency-safe rider dispatch, real-time tracking, and secure payment webhook processing.

```text
[Client / Eval Harness]
         │
         ▼
[Spring Security & Controllers]
  ├── OrderController          ──► OrderService (State Machine + Idempotency)
  ├── RiderController          ──► DispatchService (Pessimistic Locking)
  ├── TrackingController       ──► LiveTrackingService (SSE Streams)
  ├── PaymentWebhookController ──► HMAC-SHA256 Verification
  ├── EvalController           ──► Test Actor Seeding
  └── SupportController        ──► Grounded Order Status
         │
         ▼
[Spring Data JPA / Hibernate]
         │
         ▼
     [MySQL DB]
     
  ```

## Key Design Decisions & Trade-offs

1. **Preventing Double Assignment (Concurrency Control)**
   - **Approach:** When an order is dispatched or accepted, the backend uses **JPA Pessimistic Locking** and validates the `DispatchOffer` status and rider capacity inside a database transaction.
   - **Trade-off:** Pessimistic locking guarantees zero double assignments under parallel dispatch, at the cost of slightly higher lock contention under extreme load.

2. **Offer Timeout Handling (30s Window)**
   - **Approach:** Each dispatch offer stores an `expiresAt` timestamp. If a rider attempts to accept after the timeout, the offer is rejected and the order can be re-dispatched to the next nearest available rider.

3. **Order State Machine & Idempotency**
   - **Approach:** Strict legal transitions are enforced (`PLACED → ACCEPTED → READY → PICKED_UP → DELIVERED`), and `POST /api/orders` requires an `Idempotency-Key` header to prevent duplicate orders on retries.

4. **Real-Time Tracking (SSE)**
   - **Approach:** Server-Sent Events (`GET /api/orders/{id}/track`) push live status updates and rider locations over standard HTTP without the overhead of managing bidirectional WebSocket connections.

5. **Location Scaling (Current vs. Next Step)**
   - **Current:** Rider locations and online timestamps are stored in MySQL with a 60-second offline threshold.
   - **Trade-off / Future:** For high-frequency 5s pings at city scale, moving live coordinates to **Redis GEO** or **PostGIS** would significantly reduce write load on the primary relational database.

## Core Data Model
- **AppUser:** Stores customers, restaurants, and riders with auth tokens/roles.
- **Order:** Tracks customer, restaurant, assigned rider, `status`, `total`, and `idempotencyKey`.
- **Rider:** Stores current `lat`/`lng`, `online` status, `capacity`, and last ping timestamp.
- **DispatchOffer:** Links an `Order` and a `Rider` with offer `status` and `expiresAt`.
