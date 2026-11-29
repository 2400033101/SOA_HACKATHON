# Order Service

Spring Boot 3.2.5, Java 17, Eureka client. Uses in-memory storage (orders are cleared when the app restarts).

## Run
1. Extract the ZIP.
2. In Spring Tools: **File → Import → Maven → Existing Maven Projects**.
3. Select the extracted `order-service` folder and finish.
4. Make sure Eureka is running at `http://localhost:8761`.
5. Run `OrderServiceApplication.java` as **Spring Boot App**.
6. Open `http://localhost:8083/api/orders` or refresh the Eureka dashboard.

## Endpoints
- `POST /api/orders` create
- `GET /api/orders` list
- `GET /api/orders/{id}` details
- `PATCH /api/orders/{id}/status` update status
- `DELETE /api/orders/{id}` delete

Example POST JSON:
```json
{
  "customerName": "Yash",
  "item": "Veg Burger",
  "quantity": 2,
  "totalAmount": 240.00
}
```
Status update JSON: `{"status":"CONFIRMED"}`
