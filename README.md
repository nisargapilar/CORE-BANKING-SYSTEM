# Core Banking System

A secure, RESTful core banking backend built using **Java, Spring Boot, and PostgreSQL**, supporting account management, deposits, withdrawals, fund transfers, transaction history, and JWT-based authentication.

The system focuses on financial data integrity through database transactions, pessimistic locking, and idempotency handling to prevent duplicate transfers.

## Features

- **User Authentication:** User registration and login with BCrypt password hashing.
- **JWT Security:** Stateless authentication using JSON Web Tokens.
- **Account Management:** Create and view user-owned bank accounts.
- **Deposits & Withdrawals:** Secure balance updates with validation.
- **Fund Transfers:** Transfer money between accounts atomically.
- **Transaction History:** Maintain records of account transactions.
- **Pessimistic Locking:** Uses database row-level locks to prevent concurrent balance updates.
- **Idempotency:** Prevents duplicate fund transfers when clients retry requests.
- **Ownership Validation:** Restricts users to accessing their own accounts.
- **Audit Logging:** Records successful fund transfers.
- **AI Banking Assistant:** Uses Google Gemini to interpret banking-related questions and connects to secured banking APIs.

## Tech Stack

| Category | Technologies |
|---|---|
| Language | Java |
| Backend Framework | Spring Boot |
| Database | PostgreSQL |
| ORM / Data Access | Spring Data JPA, Hibernate, JdbcTemplate |
| Security | Spring Security, JWT, BCrypt |
| Database Migration | Flyway |
| API Testing | Postman, Bruno |
| AI Integration | Google Gemini API |
| Frontend | React |
| Build Tool | Maven |
| Containerization | Docker |

## Architecture

```text
                React Frontend
                      |
                      v
              Spring Security
                 JWT Filter
                      |
                      v
                 Controller
                      |
                      v
                  Service
                      |
                      v
              Repository / JDBC
                      |
                      v
                 PostgreSQL
```

The application follows a layered architecture that separates request handling, business logic, database operations, and security configuration.

## Database Design

The application uses PostgreSQL with the following primary tables:

| Table | Description |
|---|---|
| users | Stores user credentials and authentication details |
| accounts | Stores bank account information and balances |
| transactions | Maintains deposit, withdrawal, and transfer history |
| transfers | Tracks processed idempotency keys |
| audit_logs | Records successful fund transfer operations |

### Database Integrity

- Uses `NUMERIC(19,2)` for monetary values.
- Uses `BigDecimal` in Java to avoid floating-point precision issues.
- Enforces non-negative account balances through database constraints.
- Uses unique constraints for account numbers.
- Uses Flyway for version-controlled database migrations.
- Uses Hibernate schema validation instead of automatic schema generation.

## Key Technical Implementations

### 1. Atomic Fund Transfers

Fund transfers are implemented using Spring's `@Transactional` annotation.

A transfer involves:
1. Validating account ownership.
2. Locking sender and receiver accounts.
3. Checking the sender's available balance.
4. Debiting the sender.
5. Crediting the receiver.
6. Recording transaction history and audit information.

All database changes commit together or roll back together if an operation fails.

### 2. Concurrency Control

Uses pessimistic write locking (`PESSIMISTIC_WRITE`) to prevent simultaneous transactions from modifying the same account balance incorrectly.

Accounts are locked in a consistent account-number order to reduce deadlock risks during transfers.

### 3. Idempotency

Fund transfers support an `Idempotency-Key` request header.

- New key: Processes the transfer.
- Existing key with identical details: Prevents duplicate processing.
- Existing key with different details: Returns HTTP 409 Conflict.

A database uniqueness constraint provides an additional safeguard against duplicate requests.

### 4. Authentication and Authorization

- Passwords are stored using BCrypt hashing.
- JWT tokens are signed using HS256.
- Spring Security validates incoming bearer tokens.
- Account ownership checks prevent unauthorized access.
- Sensitive configuration values are supplied through environment variables.

### 5. AI Banking Assistant

Integrates Google Gemini to interpret natural-language banking questions.

The model identifies the requested operation, while the React frontend calls the existing authenticated banking APIs to retrieve account information.

The LLM does not directly access the database or execute financial transactions.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate and obtain JWT |
| POST | `/api/accounts` | Create a bank account |
| GET | `/api/accounts` | List user-owned accounts |
| GET | `/api/accounts/{number}` | Retrieve account details |
| POST | `/api/accounts/{number}/deposit` | Deposit money |
| POST | `/api/accounts/{number}/withdraw` | Withdraw money |
| GET | `/api/accounts/{number}/transactions` | Retrieve transaction history |
| POST | `/api/transfers` | Transfer funds |
| POST | `/api/chat` | Process banking assistant queries |

## Getting Started

### Prerequisites

- Java 17 or compatible version required by the project
- Maven
- PostgreSQL
- Node.js and npm (for the React frontend)
- Google Gemini API key (for AI assistant functionality)

### 1. Clone the Repository

```bash
git clone https://github.com/nisargapilar/CORE-BANKING-SYSTEM.git
cd CORE-BANKING-SYSTEM
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE bankdb;
```

Configure the database credentials in your environment or application configuration.

### 3. Configure Environment Variables

Set the following variables according to your application configuration:

```env
DB_URL=jdbc:postgresql://localhost:5432/bankdb
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password

JWT_SECRET=your_secure_jwt_secret
GEMINI_API_KEY=your_gemini_api_key
```

Do not commit actual credentials or API keys to GitHub.

### 4. Run the Backend

```bash
mvn clean install
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8081
```

### 5. Run the Frontend

Navigate to the frontend directory:

```bash
cd frontend
npm install
npm run dev
```

Use the frontend development URL printed by Vite.

## API Authentication

After successful login, the server returns a JWT.

Include the token in subsequent authenticated requests:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

For fund transfers, include an idempotency key:

```http
Idempotency-Key: unique-request-id
```

## Future Improvements

- Automated unit and integration testing.
- Concurrent transaction testing.
- Pagination for transaction history.
- Idempotency support for deposits and withdrawals.
- Refresh token implementation.
- API rate limiting.
- Improved audit logging.
- Additional database indexing and performance optimization.

## Project Objective

The objective of this project is to understand and implement backend engineering concepts used in financial applications, particularly transaction management, database consistency, concurrency control, secure authentication, and reliable REST API development.

---

**Developed by:** Nisarga P

**GitHub:** [github.com/nisargapilar](https://github.com/nisargapilar)
