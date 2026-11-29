# Restaurant Service

Spring Boot 3.2.5 / Java 17 Eureka client. Restaurant data is stored in memory and is cleared when the application restarts.

## Import and run in Spring Tools
1. Extract this ZIP.
2. Select **File → Import → Maven → Existing Maven Projects**.
3. Choose the extracted `restaurant-service` folder and click **Finish**.
4. Start Eureka Server at `http://localhost:8761`.
5. Right-click `RestaurantServiceApplication.java` → **Run As → Spring Boot App**.
6. Open `http://localhost:8082/api/restaurants` or refresh the Eureka dashboard.

## Endpoints
- `POST /api/restaurants` — create restaurant
- `GET /api/restaurants` — list restaurants
- `GET /api/restaurants/{id}` — get one restaurant
- `PUT /api/restaurants/{id}` — update restaurant
- `DELETE /api/restaurants/{id}` — delete restaurant

Example POST JSON:
```json
{
  "name": "QuickBite Cafe",
  "cuisine": "Indian",
  "address": "Bengaluru",
  "phone": "9876543210",
  "open": true
}
```
