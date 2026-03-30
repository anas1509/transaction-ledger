# Transaction Ledger Service

A Spring Boot microservice that provides a secure **transaction ledger** for high‑value clients. It allows users to register, authenticate via JWT, record financial transactions, and retrieve their own transaction history with strong authorization controls and robust validation.

---

## Architecture Overview

### Technology Stack
- **Language:** Java 21
- **Framework:** Spring Boot 3.5.x
- **Database:** PostgreSQL 16
- **Build Tool:** Maven
- **Security:** Spring Security with JWT-based authentication
- **Database Access:** Spring Data JPA (Hibernate)
- **Validation:** Jakarta Bean Validation (Hibernate Validator)
- **Documentation:** springdoc-openapi (OpenAPI 3.0) + Swagger UI
- **Observability:** Spring Boot Actuator + Micrometer + Prometheus registry
- **Containerization:** Docker + Docker Compose

### Main Modules / Packages

Under `src/main/java/rs2/assignment/transaction_ledger`:

- `config`
  - Security configuration (JWT filter, stateless session management, CSRF behavior)
  - OpenAPI/Swagger configuration
  - Exception handling configuration
- `controller`
  - `UserController` – registration, login, and user info endpoints
  - `TransactionController` – create and query transactions for the authenticated user
- `dto`
  - Request/response DTOs for authentication, registration, transaction creation, and transaction listing
- `enums`
  - Enumerations such as currency types, etc.
- `exceptionHandlers`
  - Global exception handlers for validation and domain errors
- `filter`
  - JWT authentication filter that reads the JWT from the `Authorization` header and populates the Spring Security context
- `model`
  - `User` – represents an account holder
  - `Transaction` – represents a ledger transaction (amount, currency, description, counterparty IBAN, user relationship)
  - `BaseEntity` – common audit fields (`id`, `createdAt`, `createdBy`, etc.)
- `repo`
  - Spring Data JPA repositories for `User` and `Transaction`
- `service`
  - `UserService` – registration, login (JWT generation), and user-related logic
  - `TransactionService` – create transaction, pagination and filtering logic, BOLA enforcement (only return data for the authenticated user)
- `util`
  - Common helper utilities
- `util.dto`
  - Generic pagination and filtering DTOs (`PageRequestDto`, `FilterDto`, `PageResponseDto`, etc.) used to drive dynamic, type-safe querying of transactions
- `validator`
  - Custom validators, e.g. `@ValidIban` for IBAN validation and any additional business validations

### Security & BOLA (Broken Object Level Authorization)

- **Authentication**: JWT-based. Users authenticate via `/transaction-ledger/auth/apiLogin` and receive a signed JWT.
- **Authorization**:
  - The JWT is sent on subsequent requests in the `Authorization` header (raw token, no `Bearer` prefix, matching the `app.security.jwt-header` property).
  - A custom security filter validates the token and sets the `Authentication` in the SecurityContext.
  - `TransactionService` always restricts queries to the **currently authenticated user**, preventing access to other users' transactions (BOLA prevention).
- **Password Storage**: Passwords are stored as BCrypt hashes.

---

## Running the Application with Docker

This project includes a `Dockerfile` for the application and a `docker-compose.yml` that starts both PostgreSQL and the Spring Boot service.

### 1. Build the JAR

From the `transaction-ledger` directory, build the Spring Boot fat jar:

```powershell
cd C:\Users\user\Desktop\Anas\projects\rs2\transaction-ledger
mvn clean package -DskipTests
```

This produces:
- `target/transaction-ledger-0.0.1-SNAPSHOT.jar`

The `Dockerfile` is already configured to copy this JAR:

```dockerfile
COPY target/transaction-ledger-0.0.1-SNAPSHOT.jar app.jar
```

### 2. Build and Run via Docker Compose

From the same directory (`transaction-ledger`):

```powershell
docker compose build
docker compose up
```

What this does:
- Starts a **PostgreSQL 16** container named `postgres` with:
  - Database: `transaction_ledger`
  - User: `postgres`
  - Password: `postgres`
  - Port mapping: host `5433` → container `5432`
  - Initializes schema using `src/main/resources/DB/schema.sql`.
- Builds and starts the **transaction-ledger** application container:
  - Uses the `Dockerfile` in this project
  - Exposes port `8080` on the host
  - Connects to the `postgres` service using environment variables:
    - `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/transaction_ledger`
    - `SPRING_DATASOURCE_USERNAME=postgres`
    - `SPRING_DATASOURCE_PASSWORD=postgres`
  - Configures JPA/Hibernate and JWT secret via environment variables defined in `docker-compose.yml`.

After the containers are healthy, the app is available at:

- Base URL: `http://localhost:8080/transaction-ledger`

To stop the stack:

```powershell
docker compose down
```

---

## OpenAPI 3.0 & Swagger UI

The service uses `springdoc-openapi-starter-webmvc-ui` to generate OpenAPI 3.0 documentation and serve the Swagger UI.

Once the application is running, you can access:

- **Swagger UI:**  
  `http://localhost:8080/transaction-ledger/swagger-ui.html`

- **OpenAPI JSON:**  
  `http://localhost:8080/transaction-ledger/v3/api-docs`

- **OpenAPI YAML:**  
  `http://localhost:8080/transaction-ledger/v3/api-docs.yaml`

These endpoints describe all controllers, DTOs, and validation rules using OpenAPI 3.0.

---

## Health & Actuator Endpoints

Spring Boot Actuator is enabled. Key endpoints:

- **Health Check:**  
  `GET http://localhost:8080/transaction-ledger/actuator/health`

- **Info:**  
  `GET http://localhost:8080/transaction-ledger/actuator/info`

All actuator endpoints are exposed over HTTP (see `application.yml`).

---

## Postman Collection

A ready-to-use Postman collection is provided in the project root:

- File: `transaction-ledger-collection.postman_collection.json`

It includes example requests for the main flows:

1. **Health Check**  
   `GET http://localhost:8080/transaction-ledger/actuator/health`

2. **User Registration**  
   `POST http://localhost:8080/transaction-ledger/auth/register`  
   Body (JSON example):
   ```json
   {
     "name": "Anas Momani",
     "email": "anasmomani@gmail.com",
     "mobileNumber": "00962784563214",
     "pwd": "Admin@123"
   }
   ```

3. **Login (Obtain JWT)**  
   `POST http://localhost:8080/transaction-ledger/auth/apiLogin`  
   Body:
   ```json
   {
     "username": "anasmomani@gmail.com",
     "password": "Admin@123"
   }
   ```
   The response contains a JWT token to be used in the `Authorization` header for subsequent calls.

4. **Get Current User Details**  
   `GET http://localhost:8080/transaction-ledger/auth/user`  
   Headers:
   ```
   Authorization: <JWT_TOKEN_FROM_LOGIN>
   ```

5. **Create Transaction**  
   `POST http://localhost:8080/transaction-ledger/transaction`  
   Headers:
   ```
   Authorization: <JWT_TOKEN_FROM_LOGIN>
   ```
   Body (JSON example):
   ```json
   {
     "amount": 10.00,
     "currency": "JOD",
     "description": "Test transaction",
     "counterPartyIban": "AL35202111090000000001234567"
   }
   ```

6. **Get Paginated Transactions**  
   (Depending on your final API design – for example, using a `PageRequestDto`):

   ```http
   POST http://localhost:8080/transaction-ledger/transaction/page
   ```

   Body example (adjust to your actual `PageRequestDto` fields):
   ```json
   {
     "page": 0,
     "size": 20,
     "sort": ["createdAt,desc"],
     "filters": [
       {
         "field": "amount",
         "operator": "GREATER_THAN",
         "value": "0"
       }
     ]
   }
   ```

Import the collection into Postman and adjust tokens and payloads as needed.

---

## Security Flow (End-to-End)

1. **Register** a new user via `/auth/register`.
2. **Login** with `/auth/apiLogin` to receive a JWT.
3. For any protected endpoint (e.g. `/transaction` or `/auth/user`), include the header:

   ```http
   Authorization: <JWT_TOKEN>
   ```

4. The JWT is validated by the security filter, and the authenticated user is derived from the token claims.
5. `TransactionService` uses the authenticated principal to ensure that only the owner's transactions are returned.

---

## Local Non‑Docker Run (Optional)

If you want to run the app directly from your machine (outside Docker):

1. Ensure PostgreSQL is running locally with:
   - Database: `transaction_ledger`
   - User: `postgres`
   - Password: `postgres`
   - Port: `5432`
2. Apply the schema from `src/main/resources/DB/schema.sql`.
3. From the `transaction-ledger` directory:

   ```powershell
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

4. The app is available at:

   - `http://localhost:8080/transaction-ledger`
   - Swagger UI at `http://localhost:8080/transaction-ledger/swagger-ui.html`

---

## Notes

- All domain, DTO, and controller classes are annotated for validation and OpenAPI documentation (via springdoc).
- The design emphasizes **defensive programming**, **data integrity**, and **BOLA prevention**.
- For production, you should:
  - Store the `JWT_SECRET_KEY` securely (e.g., environment variable or vault).
  - Configure HTTPS termination in your gateway/load balancer.
  - Tighten actuator exposure as needed.

