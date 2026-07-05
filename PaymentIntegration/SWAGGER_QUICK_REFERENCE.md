# Swagger/OpenAPI Quick Reference

This document provides quick access to Swagger/OpenAPI documentation and interactive testing for the PaymentIntegration service.

## Access Points

When the application is running (default: `http://localhost:8087`), access Swagger and OpenAPI documentation:

### 1. Interactive Swagger UI (Recommended)
**URL:** http://localhost:8087/swagger-ui.html

Features:
- Interactive API browser
- Test endpoints directly with "Try it out" buttons
- View request/response schemas
- See example values
- View all status codes for each endpoint

### 2. OpenAPI JSON
**URL:** http://localhost:8087/v3/api-docs

Raw OpenAPI 3.0 specification in JSON format. Useful for:
- Importing into tools like Insomnia, Postman
- Code generation
- Integration with CI/CD pipelines

### 3. OpenAPI YAML
**URL:** http://localhost:8087/v3/api-docs.yaml

Same as above but in YAML format.

---

## API Organization

Endpoints are grouped by the following **tags** in Swagger UI:

### Orders
- `POST /orders` — Create a new order
- `GET /orders` — Retrieve all orders
- `GET /orders/{id}` — Get order by ID
- `PUT /orders/status` — Update order status

### Payments
- `POST /payments/create` — Create a Razorpay payment link

### Payment Responses
- `POST /payments/response` — Save payment response details
- `GET /payments/response` — Get all payment responses
- `GET /payments/response/order/{orderId}` — Get by order ID
- `GET /payments/response/payment/{paymentId}` — Get by payment ID

---

## Using Swagger UI

1. **Start the application:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

2. **Open in browser:**
   Navigate to http://localhost:8087/swagger-ui.html

3. **Test an endpoint:**
   - Click the endpoint to expand it
   - Click "Try it out" button
   - Fill in request body/parameters
   - Click "Execute"
   - View the response

4. **View schema:**
   - Look at the "Responses" section for response structure
   - Schemas are defined at the bottom of the page

---

## Typical Workflow

1. **Create an order** (POST /orders)
   ```json
   {
     "email": "customer@example.com",
     "contact": "9876543210",
     "amount": 5000,
     "name": "John Doe",
     "address": "123 Main St"
   }
   ```
   Response will have an `orderId`.

2. **Create payment link** (POST /payments/create)
   - Use the same order JSON above
   - Get Razorpay payment link URL

3. **Save payment response** (POST /payments/response)
   - After customer completes payment, save the response:
   ```json
   {
     "orderId": 1,
     "paymentId": "pay_ABC123",
     "paymentLinkId": "plink_ABC",
     "paymentStatus": "SUCCESS",
     "paymentSignature": "signature"
   }
   ```

4. **Check status** (GET /payments/response/order/{orderId})
   - Verify payment was recorded

---

## Alternatives

- **Postman Collection:** See `collections/AllControllers.postman_collection.json` for pre-built requests
- **cURL/curl commands:** Use `v3/api-docs` JSON to generate requests manually

---

## Configuration

OpenAPI documentation is configured in:
- `src/main/java/com/payment/paymentIntegration/config/OpenAPIConfig.java` — API title, version, contact info
- Controller annotations (`@Tag`, `@Operation`, `@ApiResponse`) — Endpoint descriptions

---

## Troubleshooting

**Swagger UI not loading?**
- Ensure the application is running on port 8087
- Check if `springdoc-openapi-starter-webmvc-ui` dependency was added to `pom.xml`
- Verify the application started without errors (`.\mvnw.cmd spring-boot:run`)

**Endpoints not appearing in Swagger?**
- Confirm controllers have `@RestController` annotation
- Check if methods have `@GetMapping`, `@PostMapping`, etc.
- Rebuild project: `.\mvnw.cmd clean compile`


