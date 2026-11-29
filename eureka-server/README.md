# Eureka Server — standalone

This ZIP contains only the Eureka Server for the PS014 Food Delivery project.

## Requirements
- JDK 17
- Spring Tool Suite (STS) with Maven support, or Maven installed

## Import into STS
1. Extract the ZIP and keep the folder name `eureka-server`.
2. In STS, select **File → Import → Maven → Existing Maven Projects**.
3. Browse to the extracted `eureka-server` folder and click **Finish**.
4. Wait for Maven dependencies to download.
5. Right-click the project → **Run As → Spring Boot App**.

## Dashboard
Open http://localhost:8761 in your browser.

## Important
Start this Eureka Server before the API Gateway and other services. They should point to `http://localhost:8761/eureka/`.
