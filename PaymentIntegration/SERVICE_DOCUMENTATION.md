# PaymentIntegration Service — Documentation

This document describes the PaymentIntegration Spring Boot service: how to run it, its REST API endpoints, request/response shapes, Postman collections, configuration, and known issues.

--

Table of contents
- Project overview
- Prerequisites
- Run the service
- Configuration
- Data models (entities / DTOs)
- API reference (endpoints)
- Postman collection and environment
- Tests
- Known issues and recommendations
- Contact / next steps

--

Project overview
----------------
`PaymentIntegration` is a Spring Boot application that provides a small payment-related API. It supports creating orders, creating payment links (Razorpay), and storing/retrieving payment responses.

Primary packages:
- `com.payment.paymentIntegration.controller` — REST controllers
- `com.payment.paymentIntegration.entity` — JPA entities
- `com.payment.paymentIntegration.dto` — request/response DTOs
- `com.payment.paymentIntegration.service` — business logic


Prerequisites
-------------
- Java 17+ (or the version configured by the project)
- Maven (the repository includes the Maven wrapper `mvnw.cmd`)
- MySQL (or change `spring.datasource.url` to a DB you use)


Run the service
---------------
From project root (Windows PowerShell):
```
.\mvnw.cmd spring-boot:run
```
This uses the Maven wrapper supplied in the repository. The application default port is taken from `src/main/resources/application.properties` (`server.port=8087`).


Configuration
-------------
Configuration is in `src/main/resources/application.properties`. Important keys:

- `server.port` — application HTTP port (default `8087`)
- `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password` — database connection
- `razorpay.api.key` and `razorpay.api.secret` — Razorpay credentials (used by the payment service)

If you change the port or host, update the Postman environment or the `baseUrl` variable inside the Postman environment file.


Data models (summary)
---------------------
Orders entity (`com.payment.paymentIntegration.entity.Orders`)
- `orderId` (Long)
- `email` (String)
- `contact` (String)
- `amount` (int)
- `name` (String)
- `address` (String)
- `status` (enum `Status`, default PENDING)

PaymentResponse entity (`com.payment.paymentIntegration.entity.PaymentResponse`)
- `id` (String, UUID generated)
- `orderId` (Long)
- `paymentId` (String)
- `paymentLinkId` (String)
- `paymentStatus` (String)
- `paymentSignature` (String)

RazorpayResponse DTO (`com.payment.paymentIntegration.dto.RazorpayResponse`)
- Represents the response shape returned by Razorpay when a payment link is created. Includes fields such as `id`, `amount`, `currency`, `customer`, `short_url`, `status`, etc.

StatusRequestDto (`com.payment.paymentIntegration.dto.StatusRequestDto`)
- `orderId` (Long)
- `status` (enum `Status` — values: PENDING, SUCCESS, COMPLETED)


API reference
-------------
Base URL: `http://localhost:8087` (default). Use the Postman environment to change this quickly.

1) OrderController — `@RequestMapping("/orders")`

- POST /orders
  - Description: Create a new order
  - Request body (application/json): Orders object
    Example:
    {
      "email": "customer@example.com",
      "contact": "9876543210",
      "amount": 5000,
      "name": "John Doe",
      "address": "123 Main St"
    }
  - Response: 200 OK with created `Orders` JSON

- GET /orders
  - Description: Retrieve all orders
  - Response: 200 OK with array of `Orders`

- GET /orders/{id}
  - Description: Retrieve order by id
  - Path variable: `id` (Long)
  - Responses: 200 OK with `Orders` or 404 Not Found if not present

- PUT /orders/status
  - Description: Update status of an order
  - Request body example:
    {
      "orderId": 1,
      "status": "SUCCESS"
    }
  - Responses: 200 OK with updated `Orders` or 404 Not Found


2) PaymentController — `@RequestMapping("/payments")`

- POST /payments/create
  - Description: Create a Razorpay payment link for an order
  - Request body: `Orders` JSON (same shape as above)
  - Response: 200 OK with `RazorpayResponse` JSON returned by the payment service
  - Sample `RazorpayResponse` (partial):
    {
      "id": "plink_ABC123",
      "amount": 5000,
      "currency": "INR",
      "customer": { "contact": "9876543210", "email": "customer@example.com", "name": "John Doe" },
      "short_url": "https://rzp.io/i/xxxx",
      "status": "created"
    }


3) PaymentResponseController — `@RequestMapping("/payments/response")`

- POST /payments/response
  - Description: Save a payment response (webhook or client callback)
  - Request body example:
    {
      "orderId": 1,
      "paymentId": "pay_ABC123",
      "paymentLinkId": "plink_ABC",
      "paymentStatus": "SUCCESS",
      "paymentSignature": "signature"
    }
  - Response: 201 Created with saved `PaymentResponse`

- GET /payments/response
  - Description: Retrieve all saved payment responses
  - Response: 200 OK with array of `PaymentResponse`

- GET /payments/response/order/{orderId}
  - Description: Retrieve payment response for a given orderId
  - Path variable: `orderId` (Long)
  - Response: 200 OK with `PaymentResponse` or 404 Not Found

- GET /payments/response/payment/{paymentId}
  - Description: Retrieve payment response for a given paymentId
  - Path variable: `paymentId` (String)
  - Response: 200 OK with `PaymentResponse` or 404 Not Found


Swagger/OpenAPI documentation
------------------------------
The service now includes Swagger/OpenAPI documentation using Springdoc-OpenAPI. Once you start the application, interactive API documentation is available at:

- **Swagger UI** (interactive): http://localhost:8087/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8087/v3/api-docs
- **OpenAPI YAML**: http://localhost:8087/v3/api-docs.yaml

Using Swagger UI:
1. Start the application (`.\mvnw.cmd spring-boot:run`)
2. Open your browser to http://localhost:8087/swagger-ui.html
3. Expand each endpoint to see:
   - Description and operation summary
   - Request/response schemas
   - Try-it-out button to test directly
   - Response examples and status codes

Endpoints are organized by tags/controllers:
- **Orders** — All order management endpoints
- **Payments** — Payment link creation endpoints
- **Payment Responses** — Payment response storage and retrieval endpoints


Postman collection and environment
---------------------------------
I added a ready-to-import Postman collection and environment to the repository under the `collections/` folder.

- Collection file: `collections/AllControllers.postman_collection.json`
- Environment file: `collections/PaymentIntegration.postman_environment.json`

Import steps:
1. Open Postman -> File -> Import -> select the collection JSON file above.
2. Import the environment JSON file and select it in Postman's environment selector.
3. Run requests. The collection uses `{{baseUrl}}` which is set to `http://localhost:8087` in the environment.

You can also use Swagger UI (see above) for a browser-based testing interface.


Tests
-----
Unit and integration tests exist in the project and were executed by Maven Surefire in previous runs (see `target/surefire-reports`). To run tests locally:

```
.\mvnw.cmd test
```


Known issues & recommendations
------------------------------
- Bug: In `PaymentResponseController.java` the endpoint annotated with `@GetMapping("/payment/{paymentId}")` uses a method parameter annotated with `@PathVariable("orderId") Long orderId`. This is a mismatch: the path variable name and method parameter name/type are incorrect. Recommendation: change the method signature to use `@PathVariable("paymentId") String paymentId` (and route to a service method that looks up by paymentId) or adjust the path if the intention was to lookup by `orderId`.

- Security: Razorpay API keys are stored in `application.properties` in this codebase. Avoid committing secrets in source control. Use environment-specific secure configuration (environment variables, Spring Cloud Config, Vault, etc.) for production.

- Validation: The controllers currently accept DTOs without explicit validation annotations (`@Valid`). Consider adding validation, appropriate exception handling, and standardized error responses.

- Response status consistency: Pay attention to status codes (e.g., POST /orders returns 200 OK; you might prefer 201 Created for new resources).


What's included for API documentation
--------------------------------------
### Added dependencies (pom.xml ):
- `springdoc-openapi-starter-webmvc-ui:2.0.2` — Provides OpenAPI 3.0 schema generation and Swagger UI for Spring Boot 3.x

### Added configuration class:
- `com.payment.paymentIntegration.config.OpenAPIConfig` — Customizes the OpenAPI info (title, version, description, contact, server URL)

### Added annotations to controllers:
- `@Tag` on each controller — Groups endpoints by feature
- `@Operation` on each endpoint — Describes what the endpoint does
- `@ApiResponse` on endpoints — Documents response codes and content schemas

These annotations make the Swagger/OpenAPI documentation rich and interactive.


Contact / next steps
-------------------
If you want I can:
- Split the large Postman collection into one collection per controller.
- Fix the `PaymentResponseController` bug and add unit tests for that endpoint.
- Add additional validation decorators and error documentation.
- Add CI steps to run unit tests and static analysis.

--

Files added to repository for convenience:
- `collections/AllControllers.postman_collection.json`
- `collections/PaymentIntegration.postman_environment.json`

End of document.

