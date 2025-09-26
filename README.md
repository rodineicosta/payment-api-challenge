# Payment API - FADESP Technical Challenge

A REST API for receiving payments from individuals and companies, built with Spring Boot and Java 17.

## 🚀 Features

- **Payment Processing**: Receive and store payments with multiple payment methods.
- **Status Management**: Update payment status through processing lifecycle.
- **Advanced Filtering**: Search payments by debt code, payer document, or status.
- **Logical Deletion**: Safely remove pending payments without losing data.
- **Input Validation**: Comprehensive validation including CPF/CNPJ and card number verification.
- **Error Handling**: Standardized JSON error responses.
- **Database**: H2 in-memory database for easy testing and deployment.

## 📋 Requirements

- Java 17 or higher.
- Maven 3.6 or higher.

## 🛠️ Installation & Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/rodineicosta/payment-api-challenge
   cd payment-api-challenge
   ```

2. **Build the project**
   ```bash
   ./mvnw clean install
   ```

3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the API**
   - API Base URL: `http://localhost:8080/api/v1/payments`
   - H2 Console: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:paymentdb`
     - Username: `admin`
     - Password: `admin`

## 📚 API Documentation

### Payment Methods
- `boleto` - Bank slip.
- `pix` - PIX instant payment.
- `cartao_credito` - Credit card.
- `cartao_debito` - Debit card.

### Payment Status
- `PENDING_PROCESSING` - Payment received, awaiting processing.
- `PROCESSED_SUCCESS` - Payment processed successfully.
- `PROCESSED_FAILURE` - Payment processing failed.
- `INACTIVE` - Payment logically deleted.

### Status Transition Rules
- `PENDING_PROCESSING` → `PROCESSED_SUCCESS` ✅
- `PENDING_PROCESSING` → `PROCESSED_FAILURE` ✅
- `PENDING_PROCESSING` → `INACTIVE` ✅ (logical deletion)
- `PROCESSED_SUCCESS` → (no changes allowed) ❌
- `PROCESSED_FAILURE` → `PENDING_PROCESSING` ✅

## 🔗 API Endpoints

### 1. Create Payment
**POST** `/api/v1/payments`

Creates a new payment with `PENDING_PROCESSING` status.

**Request Body:**
```json
{
  "debtCode": 1001,
  "payerDocument": "12345678901",
  "paymentMethod": "PIX",
  "cardNumber": null,
  "amount": 250.00
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "debtCode": 1001,
  "payerDocument": "123***.***-01",
  "paymentMethod": "PIX",
  "maskedCardNumber": null,
  "amount": 250.00,
  "status": "PENDING_PROCESSING",
  "createdAt": "2024-01-15T10:00:00",
  "updatedAt": null
}
```

### 2. Update Payment Status
**PUT** `/api/v1/payments/{paymentId}/status`

Updates the payment status according to business rules.

**Request Body:**
```json
{
  "status": "PROCESSED_SUCCESS"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "debtCode": 1001,
  "payerDocument": "123***.***-01",
  "paymentMethod": "PIX",
  "maskedCardNumber": null,
  "amount": 250.00,
  "status": "PROCESSED_SUCCESS",
  "createdAt": "2024-01-15T10:00:00",
  "updatedAt": "2024-01-15T14:30:00"
}
```

### 3. List Payments
**GET** `/api/v1/payments`

Retrieves all active payments with optional filtering.

**Query Parameters:**
- `debtCode` (optional): Filter by debt code.
- `payerDocument` (optional): Filter by CPF/CNPJ.
- `status` (optional): Filter by payment status.

**Examples:**
- `GET /api/v1/payments` - All payments.
- `GET /api/v1/payments?debtCode=1001` - Payments for debt 1001.
- `GET /api/v1/payments?status=PENDING_PROCESSING` - Pending payments.
- `GET /api/v1/payments?payerDocument=12345678901&status=PROCESSED_SUCCESS` - Combined filters.

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "debtCode": 1001,
    "payerDocument": "123***.***-01",
    "paymentMethod": "PIX",
    "maskedCardNumber": null,
    "amount": 250.00,
    "status": "PENDING_PROCESSING",
    "createdAt": "2024-01-15T10:00:00",
    "updatedAt": null
  }
]
```

### 4. Get Payment by ID
**GET** `/api/v1/payments/{paymentId}`

Retrieves a specific payment by its ID.

**Response (200 OK):**
```json
{
  "id": 1,
  "debtCode": 1001,
  "payerDocument": "123***.***-01",
  "paymentMethod": "PIX",
  "maskedCardNumber": null,
  "amount": 250.00,
  "status": "PENDING_PROCESSING",
  "createdAt": "2024-01-15T10:00:00",
  "updatedAt": null
}
```

### 5. Delete Payment (Logical)
**DELETE** `/api/v1/payments/{paymentId}`

Logically deletes a payment (sets status to `INACTIVE`). Only payments with `PENDING_PROCESSING` status can be deleted.

**Response (204 No Content)**

### 6. Health Check
**GET** `/api/v1/payments/health`

Simple health check endpoint.

**Response (200 OK):**
```
"Payment API is running"
```

## 🧪 Sample Requests

### Credit Card Payment
```json
{
  "debtCode": 1002,
  "payerDocument": "12345678000195",
  "paymentMethod": "CARTAO_CREDITO",
  "cardNumber": "4532123456789012",
  "amount": 1500.75
}
```

### Debit Card Payment
```json
{
  "debtCode": 1003,
  "payerDocument": "98765432100",
  "paymentMethod": "CARTAO_DEBITO",
  "cardNumber": "5555444433332222",
  "amount": 350.25
}
```

### Bank Slip Payment
```json
{
  "debtCode": 1004,
  "payerDocument": "11222333000181",
  "paymentMethod": "BOLETO",
  "cardNumber": null,
  "amount": 800.50
}
```

## 🔍 Validation Rules

### CPF Validation
- Must be 11 digits.
- Check digits must be valid.
- Cannot have all same digits (e.g., 99999999999).

### CNPJ Validation
- Must be 14 digits.
- Check digits must be valid.
- Cannot have all same digits (e.g., 99999999999999).

### Card Number Validation
- Required for credit and debit card payments.
- Must be 13-19 digits.
- Must pass Luhn algorithm validation.
- Not allowed for PIX and boleto payments.

### Business Rules
- Payment amount must be greater than zero.
- Card number is required only for card payments.
- Status transitions must follow defined rules.
- Only pending payments can be logically deleted.

## ❌ Error Responses

All errors follow a standardized format:

```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Validation failed for the request",
  "status": 400,
  "timestamp": "2024-01-15T10:00:00",
  "details": [
    "debtCode: must be greater than 0",
    "amount: must be greater than 0.01"
  ]
}
```

### Error Codes
- `VALIDATION_ERROR` (400) - Request validation failed.
- `BUSINESS_RULE_VIOLATION` (400) - Business rule violation.
- `RESOURCE_NOT_FOUND` (404) - Payment not found.
- `INVALID_PARAMETER_TYPE` (400) - Invalid parameter type.
- `INTERNAL_SERVER_ERROR` (500) - Unexpected server error.

## 🧩 Architecture

The application follows a layered architecture:

```
├── controller/     # REST endpoints
├── service/        # Business logic
├── repository/     # Data access
├── model/
│   ├── entity/     # JPA entities
│   ├── dto/        # Data transfer objects
│   └── enums/      # Enumerations
├── validator/      # Custom validators
└── exception/      # Exception handling
```

## 🗃️ Database Schema

```sql
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    debt_code INTEGER NOT NULL,
    payer_document VARCHAR(14) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    card_number VARCHAR(19),
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_PROCESSING',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

## 🔧 Configuration

Key configuration properties in `application.properties`:

- `server.port=8080` - Application port.
- `spring.h2.console.enabled=true` - Enable H2 console.
- `spring.jpa.hibernate.ddl-auto=create-drop` - Database schema management.
- `spring.jpa.show-sql=true` - Show SQL queries in logs.

## 📝 Testing

The application includes sample data for testing. You can:

1. Use the H2 console to view data.
2. Test endpoints with tools like Postman or curl.
3. Check application logs for SQL queries and debug information.

### Sample Test Data
The application starts with 5 sample payments in different states for testing all scenarios.

## 🤝 Contributing

This project was created for the FADESP technical challenge. The implementation follows:

- **Clean Code** principles.
- **SOLID** design principles.
- **REST** API best practices.
- **Spring Boot** conventions.
- **Comprehensive validation** and error handling.

## 📄 License

This project is part of a technical challenge for FADESP.
