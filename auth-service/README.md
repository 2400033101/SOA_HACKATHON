# Auth Service — standalone

This ZIP contains only the `auth-service` for the PS014 Food Delivery project.

## Requirements
- JDK 17
- Spring Tool Suite (STS) with Maven support, or Maven installed

## Import into STS
1. Extract the ZIP. Keep the folder name `auth-service`.
2. In STS, select **File → Import → Maven → Existing Maven Projects**.
3. Browse to the extracted `auth-service` folder, then click **Finish**.
4. Start Eureka Server on port `8761`.
5. Right-click `auth-service` → **Run As → Spring Boot App**.

The service runs on port `8081` and registers with Eureka as `auth-service`.

## Endpoints
- `GET http://localhost:8081/auth/health`
- `POST http://localhost:8081/auth/register` with JSON `{"username":"demo","password":"demo123"}`
- `POST http://localhost:8081/auth/login` with the same JSON

## Important
This is a learning/demo implementation: users are stored in memory and passwords are not hashed. Data is lost when the service restarts. Do not use it for real accounts or production.
