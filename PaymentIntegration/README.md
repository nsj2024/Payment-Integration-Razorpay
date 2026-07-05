# PaymentIntegration API Documentation

A Spring Boot REST API for managing orders and payments with Razorpay integration.

---

## Quick Start

### Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
The application will start on **http://localhost:8087**

### Access the Interactive API Documentation
Open in your browser:
**http://localhost:8087/swagger-ui.html**

---

## Documentation

This repository includes comprehensive documentation for the PaymentIntegration service:

### Key Documents

| Document | Purpose | Read Time |
|----------|---------|-----------|
| **[SWAGGER_QUICK_REFERENCE.md](./SWAGGER_QUICK_REFERENCE.md)** | Quick guide to using Swagger UI and OpenAPI endpoints | 5 min |
| **[SERVICE_DOCUMENTATION.md](./SERVICE_DOCUMENTATION.md)** | Complete API reference with endpoints, models, and configuration | 15 min |
| **[SWAGGER_INTEGRATION_SUMMARY.md](./SWAGGER_INTEGRATION_SUMMARY.md)** | Summary of Swagger integration and what was added | 10 min |

### Postman Collection

Import the ready-to-use Postman collection:
- **Location**: `collections/AllControllers.postman_collection.json`
- **Setup**: Also import `collections/PaymentIntegration.postman_environment.json`

---

## API Overview

### Base URL
```
http://localhost:8087
```

### API Structure

The API is organized into 3 main groups:

#### 1. Orders Management (`/orders`)
- Create orders
- Retrieve all orders
- Get order by ID
- Update order status

#### 2. Payments (`/payments`)
- Create Razorpay payment links

#### 3. Payment Responses (`/payments/response`)
- Save payment response details
- Retrieve payment responses by order or payment ID

---

## Access Endpoints

### Interactive Documentation (Recommended)
```
GET http://localhost:8087/swagger-ui.html
```
- Test endpoints directly
- View schemas
- See example responses

### OpenAPI Specification (JSON)
```
GET http://localhost:8087/v3/api-docs
```

### OpenAPI Specification (YAML)
```
GET http://localhost:8087/v3/api-docs.yaml
```

---

## Technology Stack

- **Framework**: Spring Boot 3.3.5
- **Language**: Java 17
- **Build Tool**: Maven
- **Database**: MySQL
- **API Documentation**: Springdoc-OpenAPI 2.0.2
- **ORM**: JPA/Hibernate
- **Payment Gateway**: Razorpay

---

## Project Structure

```
paymentIntegration/
├── src/main/java/com/payment/paymentIntegration/
│   ├── config/
│   │   ├── OpenAPIConfig.java          (← Swagger configuration)
│   │   └── RazorpayClientConfig.java
│   ├── controller/
│   │   ├── OrderController.java
│   │   ├── PaymentController.java
│   │   └── PaymentResponseController.java
│   ├── dto/
│   │   ├── RazorpayResponse.java
│   │   └── StatusRequestDto.java
│   ├── entity/
│   │   ├── Orders.java
│   │   ├── PaymentResponse.java
│   │   └── Status.java
│   ├── repository/
│   ├── service/
│   └── PaymentIntegrationApplication.java
├── src/main/resources/
│   └── application.properties
├── pom.xml
├── mvnw.cmd                            (← Maven wrapper)
├── openapi.json                        (← Generated OpenAPI spec)
│
├── SWAGGER_QUICK_REFERENCE.md          (← Swagger usage guide)
├── SERVICE_DOCUMENTATION.md            (← Complete API reference)
├── SWAGGER_INTEGRATION_SUMMARY.md      (← Integration details)
│
└── collections/
    ├── AllControllers.postman_collection.json
    └── PaymentIntegration.postman_environment.json
```

---

## Configuration

Edit `src/main/resources/application.properties` to configure:

```properties
# Server
server.port=8087

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/payment_service
spring.datasource.username=root
spring.datasource.password=root

# Razorpay
razorpay.api.key=your_api_key
razorpay.api.secret=your_api_secret
```

---

## API Example

### 1. Create an Order
```bash
POST /orders
Content-Type: application/json

{
  "email": "customer@example.com",
  "contact": "9876543210",
  "amount": 5000,
  "name": "John Doe",
  "address": "123 Main St"
}
```

### 2. Create Payment Link
```bash
POST /payments/create
Content-Type: application/json

{
  "email": "customer@example.com",
  "contact": "9876543210",
  "amount": 5000,
  "name": "John Doe",
  "address": "123 Main St"
}
```
Returns Razorpay payment link URL.

### 3. Save Payment Response
```bash
POST /payments/response
Content-Type: application/json

{
  "orderId": 1,
  "paymentId": "pay_ABC123",
  "paymentLinkId": "plink_ABC",
  "paymentStatus": "SUCCESS",
  "paymentSignature": "signature"
}
```

---

## Testing

### Run Unit Tests
```powershell
.\mvnw.cmd test
```

### Test via Swagger UI
1. Go to http://localhost:8087/swagger-ui.html
2. Click on an endpoint to expand it
3. Click "Try it out"
4. Fill in request body and click "Execute"

### Test via Postman
1. Import the Postman collection from `collections/AllControllers.postman_collection.json`
2. Import the environment from `collections/PaymentIntegration.postman_environment.json`
3. Run requests

---

## Known Issues

⚠️ **PaymentResponseController** — Path variable mismatch
- Endpoint: `GET /payments/response/payment/{paymentId}`
- Issue: Uses `@PathVariable("orderId")` instead of `@PathVariable("paymentId")`
- Impact: Endpoint currently looks up by orderId, not paymentId as the URL suggests
- Fix: Update the method signature and service call

---

## Build & Distribution

### Build JAR
```powershell
.\mvnw.cmd clean package
```
Output: `target/paymentIntegration-0.0.1-SNAPSHOT.jar`

### Run JAR
```powershell
java -jar target/paymentIntegration-0.0.1-SNAPSHOT.jar
```

---

## Additional Resources

- **Spring Boot Documentation**: https://spring.io/projects/spring-boot
- **Swagger/OpenAPI**: https://swagger.io/specification/
- **Razorpay API**: https://razorpay.com/docs/api/
- **JPA/Hibernate**: https://hibernate.org/

---

## Support

For questions or issues:
1. Check the [SERVICE_DOCUMENTATION.md](./SERVICE_DOCUMENTATION.md) for API details
2. Review [SWAGGER_QUICK_REFERENCE.md](./SWAGGER_QUICK_REFERENCE.md) for Swagger usage
3. Access Swagger UI at http://localhost:8087/swagger-ui.html for interactive testing

---

**Last Updated**: June 2026
**API Version**: 1.0.0


