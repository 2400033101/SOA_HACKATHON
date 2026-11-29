# Payment Service

Spring Boot 3.2.5 / Java 17 Eureka client. This starter project stores payment records in memory; data is cleared when the application restarts. It does not connect to a real payment provider or process real transactions.

## Import and run in Spring Tools
1. Extract this ZIP.
2. Choose **File → Import → Maven → Existing Maven Projects**.
3. Select the extracted `payment-service` folder and click **Finish**.
4. Start Eureka Server at `http://localhost:8761`.
5. Right-click `PaymentServiceApplication.java` → **Run As → Spring Boot App**.
6. Open `http://localhost:8084/api/payments` or refresh the Eureka dashboard.

## Endpoints
- `POST /api/payments` — create a payment record
- `GET /api/payments` — list payment records
- `GET /api/payments/{id}` — get one payment
- `PATCH /api/payments/{id}/status` — update payment status

Example POST JSON:
```json
{
  "orderId": 1,
  "amount": 240.00,
  "method": "UPI"
}
```
Status update JSON:
```json
{"status":"SUCCESS"}
```
