# Tomato Live — Food Delivery Backend

A Spring Boot REST API backend for a food delivery platform featuring an order lifecycle state machine, idempotency, nearest-rider dispatch with pessimistic locking, real-time tracking via SSE, payment webhook verification, and grounded order support.

## Tech Stack
- **Java 21 & Spring Boot 3.x**
- **Spring Data JPA / Hibernate** (Pessimistic Locking)
- **MySQL**
- **Spring Security**
- **Server-Sent Events (SSE)**

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders` | Create an order (requires `Idempotency-Key` header) |
| `GET` | `/api/orders/{id}` | Get order details (`id`, `status`, `total`) |
| `POST` | `/api/orders/{id}/status?next=ACCEPTED` | Transition order status (State Machine) |
| `GET` | `/api/orders/{id}/track` | Live SSE tracking stream |
| `POST` | `/api/riders/{riderId}/location` | Update rider location & online status |
| `GET` | `/api/riders/{riderId}/offers` | List pending dispatch offers for a rider |
| `POST` | `/api/riders/orders/{orderId}/dispatch` | Create a 30s offer for the nearest rider |
| `POST` | `/api/riders/{riderId}/offers/{offerId}/accept` | Accept a dispatch offer |
| `POST` | `/api/eval/actors` | Create test riders, restaurants, and customers |
| `POST` | `/api/payments/webhook` | Payment webhook with `X-Signature` HMAC-SHA256 verification |
| `POST` | `/api/support/ask` | Grounded order status support |

## Running Locally
```powershell
.\mvnw.cmd spring-boot:run
