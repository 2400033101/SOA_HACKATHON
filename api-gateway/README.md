# API Gateway — standalone service

Only the API Gateway is included.

## Requirements
- JDK 17
- Maven, or Spring Tool Suite (STS) with Maven support

## Import into STS
1. Extract this ZIP.
2. In STS, choose **File → Import → Maven → Existing Maven Projects**.
3. Browse to the extracted `api-gateway` folder and click **Finish**.
4. Start the Eureka Server at `http://localhost:8761`.
5. Right-click `api-gateway` → **Run As → Spring Boot App**.

Gateway port: `8080`

Routes:
- `/auth/**` → `AUTH-SERVICE`
- `/orders/**` → `ORDER-SERVICE`
- `/payments/**` → `PAYMENT-SERVICE`
- `/restaurants/**` → `RESTAURANT-SERVICE`

The other services must be running and registered in Eureka with matching application names.
