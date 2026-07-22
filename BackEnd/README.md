# Banking Management System (BMS)

A complete, production-ready Banking Management System built using Java 21, Spring Boot 3.3.x, Spring Data JPA, Hibernate, MySQL, Maven, Lombok, Spring Security with JWT Authentication, Jakarta Validation, and REST APIs.

---

## Project Overview

The **Banking Management System (BMS)** is a secure, modern REST API backend designed to support banking operations. It caters to three primary user personas:
1. **Administrators (ADMIN)**: Manage employees, customer accounts, loans, view dashboard statistics, and extract global transaction reports.
2. **Employees (EMPLOYEE)**: Assist customers with onboarding, open bank accounts, view transaction streams, and list pending loans.
3. **Customers (CUSTOMER)**: Securely self-register, manage profiles, perform self-service operations (deposit, withdraw, transfer), view balances, request mini-statements/full histories, and apply for loans.

---

## Architectural Patterns & Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 3.3.x
- **ORM & Database**: Hibernate / Spring Data JPA & MySQL
- **Security**: Stateless Spring Security 6.x utilizing JSON Web Token (JWT) Authentication and BCrypt hashing
- **Layered Architecture**: Controller -> Service -> Repository -> Database
- **DTO Pattern**: Decouples DB entities from API payloads
- **Manual Mapping**: Strict manual mapping implementation (`UserMapper`, `CustomerMapper`, etc.) to translate layers without third-party mapping reflection library costs
- **Exception Handling**: Centrally managed global exceptions via `@ControllerAdvice`

---

## Folder Structure

```text
BANKING-MANAGEMENT-SYSTEM
├── pom.xml
├── README.md
├── .gitignore
└── src
    ├── main
    │   ├── java
    │   │   └── com
    │   │       └── banking
    │   │           ├── BankingApplication.java
    │   │           ├── controller
    │   │           │   ├── AdminController.java
    │   │           │   ├── AccountController.java
    │   │           │   ├── CustomerController.java
    │   │           │   ├── LoanController.java
    │   │           │   ├── LoginController.java
    │   │           │   ├── TransactionController.java
    │   │           │   └── BankController.java
    │   │           ├── dto
    │   │           │   ├── AccountDTO.java
    │   │           │   ├── AdminDTO.java
    │   │           │   ├── CustomerDTO.java
    │   │           │   ├── EmployeeDTO.java
    │   │           │   ├── LoanDTO.java
    │   │           │   ├── TransactionDTO.java
    │   │           │   ├── UserDTO.java
    │   │           │   ├── LoginRequest.java
    │   │           │   └── JwtResponse.java
    │   │           ├── entity
    │   │           │   ├── Account.java
    │   │           │   ├── Admin.java
    │   │           │   ├── Customer.java
    │   │           │   ├── Employee.java
    │   │           │   ├── Loan.java
    │   │           │   ├── Transaction.java
    │   │           │   └── User.java
    │   │           ├── enums
    │   │           │   ├── AccountStatus.java
    │   │           │   ├── AccountType.java
    │   │           │   ├── LoanStatus.java
    │   │           │   ├── LoanType.java
    │   │           │   ├── TransactionType.java
    │   │           │   └── UserRole.java
    │   │           ├── exception
    │   │           │   ├── CustomerNotFoundException.java
    │   │           │   ├── GlobalExceptionHandler.java
    │   │           │   ├── InsufficientBalanceException.java
    │   │           │   ├── InvalidAccountException.java
    │   │           │   └── LoanNotFoundException.java
    │   │           ├── repository
    │   │           │   ├── AccountRepository.java
    │   │           │   ├── AdminRepository.java
    │   │           │   ├── CustomerRepository.java
    │   │           │   ├── EmployeeRepository.java
    │   │           │   ├── LoanRepository.java
    │   │           │   ├── TransactionRepository.java
    │   │           │   └── UserRepository.java
    │   │           ├── security
    │   │           │   ├── CustomUserDetailsService.java
    │   │           │   ├── JwtAuthenticationEntryPoint.java
    │   │           │   ├── JwtAuthenticationFilter.java
    │   │           │   ├── JwtTokenProvider.java
    │   │           │   └── SecurityConfig.java
    │   │           ├── service
    │   │           │   ├── AccountService.java
    │   │           │   ├── AdminService.java
    │   │           │   ├── BankService.java
    │   │           │   ├── CustomerService.java
    │   │           │   ├── LoanService.java
    │   │           │   ├── LoginService.java
    │   │           │   └── TransactionService.java
    │   │           │   └── impl
    │   │           │       ├── AccountServiceImpl.java
    │   │           │       ├── AdminServiceImpl.java
    │   │           │       ├── BankServiceImpl.java
    │   │           │       ├── CustomerServiceImpl.java
    │   │           │       ├── LoanServiceImpl.java
    │   │           │       ├── LoginServiceImpl.java
    │   │           │       └── TransactionServiceImpl.java
    │   │           └── util
    │   │               ├── AccountMapper.java
    │   │               ├── AdminMapper.java
    │   │               ├── CustomerMapper.java
    │   │               ├── EmployeeMapper.java
    │   │               ├── LoanMapper.java
    │   │               ├── TransactionMapper.java
    │   │               └── UserMapper.java
    │   └── resources
    │       ├── application.properties
    │       └── messages.properties
    └── test
        ├── java
        │   └── com
        │       └── banking
        │           └── BankingApplicationTests.java
        └── resources
            └── application-test.properties
```

---

## Entity Relationship & Schema Details

- **User**: Core authentication identity (holds username, password, email, role).
- **Admin**: One-to-one with User. Manages Employees, Customers.
- **Employee**: One-to-one with User. Managed by Admin. Manages Customers.
- **Customer**: One-to-one with User. Managed by Admin/Employee. Owns accounts and loans.
- **Account**: Belongs to Customer. Linked to multiple transactions as source/destination.
- **Transaction**: Logged under source (originator) and destination (recipient) accounts.
- **Loan**: Request filed by customer. Evaluated and approved/rejected by Admin.

---

## REST API Documentation

### 1. Authentication (`/api/auth`)
- `POST /api/auth/login`: Authenticate and obtain JWT.
- `POST /api/auth/register-customer`: Self-register as a CUSTOMER.

### 2. Admin operations (`/api/admin`) [ROLE_ADMIN]
- `GET /api/admin/dashboard`: View dashboard summary metrics.
- `GET /api/admin/reports`: Export full transaction logs.
- `POST /api/admin/employees`: Create new employees.
- `PUT /api/admin/employees/{id}`: Modify employee details.
- `DELETE /api/admin/employees/{id}`: Terminate employee access.
- `GET /api/admin/employees`: View all employees.
- `POST /api/admin/customers`: Onboard new customers.
- `PUT /api/admin/customers/{id}`: Update customer profile.
- `DELETE /api/admin/customers/{id}`: Delete customer.
- `GET /api/admin/customers`: View all customers.
- `POST /api/admin/accounts`: Open account.
- `PUT /api/admin/accounts/{accountNumber}/close`: Close account.
- `GET /api/admin/accounts`: Get all accounts.
- `PUT /api/admin/loans/{loanId}/approve`: Approve loan (auto-disburses funds).
- `PUT /api/admin/loans/{loanId}/reject`: Reject loan application.

### 3. Customer self-service (`/api/customer`) [ROLE_CUSTOMER]
- `GET /api/customer/profile`: Get profile details.
- `PUT /api/customer/profile`: Update details.
- `DELETE /api/customer/profile`: Delete own profile.
- `GET /api/customer/accounts`: List accounts owned.
- `GET /api/customer/loans`: List applied loans.
- `GET /api/customer/transactions`: Comprehensive ledger of own transactions.

### 4. Employee desk (`/api/bank`) [ROLE_EMPLOYEE, ROLE_ADMIN]
- `POST /api/bank/customers`: Onboard customer.
- `PUT /api/bank/customers/{id}`: Edit customer profile.
- `POST /api/bank/accounts`: Open customer account.
- `GET /api/bank/customers/{customerId}`: Get customer profile details.
- `GET /api/bank/loans/pending`: Fetch pending loan applications.
- `GET /api/bank/transactions`: Audit all transaction registers.

### 5. Accounts (`/api/accounts`) [ROLE_ADMIN, ROLE_EMPLOYEE]
- `POST /api/accounts`: Open a new savings/current account.
- `GET /api/accounts/{accountNumber}`: Search account.
- `GET /api/accounts/customer/{customerId}`: Retrieve accounts of a customer.
- `PUT /api/accounts/{accountNumber}/status`: Change account status (ACTIVE, BLOCKED, CLOSED).

### 6. Transactions (`/api/transactions`) [Authenticated]
- `POST /api/transactions/deposit`: Deposit money into account.
- `POST /api/transactions/withdraw`: Withdraw money from account.
- `POST /api/transactions/transfer`: Send funds between active accounts.
- `GET /api/transactions/statement/{accountNumber}`: Fetch mini-statement (last 10).
- `GET /api/transactions/history/{accountNumber}`: Retrieve full transaction list.

### 7. Loans (`/api/loans`) [Authenticated]
- `POST /api/loans/apply`: Submit loan request (HOME, PERSONAL, EDUCATION, VEHICLE, GOLD).
- `GET /api/loans/{loanId}/status`: Get loan status.
- `GET /api/loans/customer/{customerId}`: Retrieve loan application list.
- `GET /api/loans/emi-calculator`: Perform loan EMI calculations.

---

## Installation & Setup

### Prerequisites
- **Java**: JDK 21
- **Maven**: Version 3.8+
- **MySQL**: Running server version 8.x

### Database Configuration
1. Log in to your MySQL terminal:
   ```sql
   CREATE DATABASE banking_db;
   ```
2. Adjust username/password in [application.properties](src/main/resources/application.properties) if necessary:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```

### Compile & Build
To build the application and run test suites:
```bash
mvn clean package
```

### Running the Application
To run the server locally:
```bash
mvn spring-boot:run
```
Once started, the application creates a default Administrator user:
- **Username**: `admin`
- **Password**: `admin123`

---

## API Documentation (Swagger UI)
Once the server is running, the interactive Swagger UI and REST API catalog are accessible at:
[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
