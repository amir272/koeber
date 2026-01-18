# Korber Microservices Assignment

Two Spring Boot microservices: Inventory Service and Order Service.
Communicate via REST APIs, use H2 in-memory databases initialized with Liquibase.

## Architecture

- **Inventory Service**: Manages product batches and expiry dates. Factory Pattern for Sorting logic.
- **Order Service**: Places orders and updates inventory via Inventory Service.

## Prerequisites

- Java 17
- Maven

## Getting Started

1. **Clone the repository**
2. **Build the project**
   ```sh
   mvn clean install
   ```

3. **Run Inventory Service**
   ```sh
   cd inventory-service
   mvn spring-boot:run
   ```
   Runs on `http://localhost:8080`.
   H2 Console: `http://localhost:8080/h2-console` (User: sa, Pass: password, JDBC URL: `jdbc:h2:mem:inventorydb`)

4. **Run Order Service**
   ```sh
   cd order-service
   mvn spring-boot:run
   ```
   Runs on `http://localhost:8081`.
   H2 Console: `http://localhost:8081/h2-console` (User: sa, Pass: password, JDBC URL: `jdbc:h2:mem:orderdb`)

   *Note: Inventory Service should run before orders service.*

## API Documentation

### Inventory Service
- **GET /inventory/{productId}**: Get inventory batches sorted by expiry date.
  ```json
  [
    {
      "batchId": 1,
      "productId": 1001,
      "productName": "Laptop",
      "quantity": 68,
      "expiryDate": "2026-06-25"
    }
    ...
  ]
  ```
- **POST /inventory/update**: Update inventory (internal use logic).

### Order Service
- **POST /order**: Place an order.
  Request:
  ```json
  {
    "productId": 1001,
    "quantity": 5
  }
  ```
  Response:
  ```json
  {
    "orderId": 100,
    "productId": 1001,
    "productName": "Laptop",
    "quantity": 5,
    "status": "PLACED",
    "message": "Order placed. Inventory reserved."
  }
  ```

## Testing

Run unit and integration tests:
```sh
mvn test
```
(Run in each module directory)
