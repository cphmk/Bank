# Arkitektur – Kagerupsømagle Andelskasse

## 1. Systemoversigt

```
+-------------------------------+
|         FRONTEND              |
|  index.html  (login/register) |
|  dashboard.html  (bruger)     |
|  admin.html  (administrator)  |
|  ka.css  (styling)            |
+---------------+---------------+
                |
                | HTTP / REST (JSON)
                | fetch()
                v
+-------------------------------+
|       SPRING BOOT BACKEND     |
|        localhost:8080          |
+-------------------------------+
        |               |
        v               v
+-------------+   +-----------+
|   MySQL 8   |   | ExchangeRate|
| bankapp DB  |   |    API     |
| Docker :3306|   |  (ekstern) |
+-------------+   +-----------+
```

---

## 2. Lagdelt arkitektur (Backend)

Applikationen følger en klassisk 3-lagsarkitektur. Hvert lag har et klart ansvar, og afhængigheder peger kun nedad.

```
+-------------------------------------------------------------------+
|                       CONTROLLER-LAG                              |
|  Modtager HTTP-requests, validerer input, returnerer responses    |
|                                                                   |
|  UserController          /api/users/*                             |
|  AccountController       /api/accounts/*                          |
|  AdminController         /api/admin/*                             |
|  LoanController          /api/loan/*                              |
|  CurrencyController      /api/currency/*                          |
+--------------------------------+----------------------------------+
                                 |
                          kalder metoder
                                 |
                                 v
+-------------------------------------------------------------------+
|                        SERVICE-LAG                                |
|  Forretningslogik, validering, beregninger                        |
|  Al testbar logik lever her (unit tests med Mockito)              |
|                                                                   |
|  UserService         register, login                              |
|  AccountService      deposit, withdraw, transfer, getBalance,     |
|                      getTransactionHistory, createAccount,        |
|                      calculateInterest                            |
|  LoanService         calculateLoan (annuitetsberegning)           |
|  CurrencyService     convertCurrency (kalder ekstern API)         |
+--------------------------------+----------------------------------+
                                 |
                          kalder repositories
                                 |
                                 v
+-------------------------------------------------------------------+
|                      REPOSITORY-LAG                               |
|  JPA/Hibernate – automatisk SQL via Spring Data                   |
|                                                                   |
|  UserRepository        findByEmail, existsByEmail                 |
|  AccountRepository     findByUserId, existsByUserId               |
|  TransactionRepository findByAccountIdOrderByCreatedAtDesc        |
+--------------------------------+----------------------------------+
                                 |
                           JDBC / JPA
                                 |
                                 v
+-------------------------------------------------------------------+
|                        DATABASE                                   |
|  MySQL 8 (Docker) – charset utf8mb4                               |
|                                                                   |
|  users, accounts, transactions                                    |
+-------------------------------------------------------------------+
```

---

## 3. Request-flow (eksempel: indbetaling)

Viser hvordan en request flyder gennem alle lag fra brugerens klik til databasen og tilbage.

```
Bruger klikker "Indbetal"
        |
        v
  dashboard.html
  fetch('/api/accounts/1/deposit', { amount: 500, description: "Løn" })
        |
        v
  AccountController.deposit()
  - modtager DepositRequest DTO
  - kalder accountService.deposit(id, amount, description)
        |
        v
  AccountService.deposit()
  - validerer amount > 0
  - henter Account fra repository
  - opdaterer balance
  - gemmer Transaction
  - returnerer ny saldo
        |
        v
  AccountRepository.save(account)
  TransactionRepository.save(transaction)
        |
        v
  MySQL: UPDATE accounts SET balance = ...
         INSERT INTO transactions (...)
        |
        v
  Response: { "id": 1, "balance": 1500.00 }
  -> vises i dashboard
```

---

## 4. DTO-mønster

Controllers modtager og returnerer aldrig entiteter direkte. DTO'er (Data Transfer Objects) adskiller det eksterne API fra den interne datamodel.

```
  HTTP Request                    HTTP Response
       |                               ^
       v                               |
+-------------+                 +--------------+
|  *Request   |                 |  *Response   |
|  DTO'er     |                 |  DTO'er      |
+-------------+                 +--------------+
| DepositReq  |                 | AccountRes   |
| WithdrawReq |                 | UserRes      |
| TransferReq |                 | TransactionRes|
| RegisterReq |                 | LoanRes      |
| LoginReq    |                 | LoanPayment  |
| InterestReq |                 | CurrencyRes  |
| LoanReq     |                 | ErrorRes     |
+------+------+                 +------+-------+
       |                               ^
       v                               |
+----------------------------------------------+
|             SERVICE-LAG                      |
|  arbejder med entiteter internt              |
+----------------------------------------------+
       |                               ^
       v                               |
+-------------+                 +--------------+
|  Entiteter  | <-------------> |  Database    |
|  User       |    JPA/Hibernate|  tabeller    |
|  Account    |                 |  users       |
|  Transaction|                 |  accounts    |
+-------------+                 |  transactions|
                                +--------------+
```

---

## 5. Database-diagram (ER)

```
+-------------------+        +--------------------+        +----------------------+
|      users        |        |     accounts       |        |    transactions      |
+-------------------+        +--------------------+        +----------------------+
| PK id        BIGINT|<------| FK user_id  BIGINT |<------| FK account_id BIGINT |
|    name   VARCHAR  |  1..1 | PK id       BIGINT |  1..* | PK id         BIGINT |
|    email  VARCHAR  |       |    balance DECIMAL  |       |    type        ENUM  |
|    password VARCHAR|       +--------------------+        |    amount    DECIMAL |
|    role     ENUM   |                                     |    description VARCH |
+-------------------+                                      |    created_at TIMEST |
                                                           +----------------------+

Relationer:
  users 1 --- 1 accounts     (en bruger har en konto)
  accounts 1 --- * transactions (en konto har mange transaktioner)
```

---

## 6. Exception-håndtering

Fejl kastes i service-laget og fanges af `GlobalExceptionHandler`, som returnerer strukturerede JSON-fejlbeskeder til frontend.

```
  Service kaster exception
          |
          v
  GlobalExceptionHandler (@RestControllerAdvice)
          |
          +---> AccountNotFoundException    -> 404
          +---> InsufficientFundsException  -> 400
          +---> InvalidCredentialsException -> 401
          +---> EmailAlreadyExistsException -> 409
          +---> AccountAlreadyExistsException -> 409
          +---> UserNotFoundException       -> 404
          +---> IllegalArgumentException    -> 400
          |
          v
  { "message": "Ikke nok penge på kontoen", "status": 400 }
  -> vises som toast i frontend
```

---

## 7. Filstruktur

```
SQ_exam_F2026/
+-- backend/
|   +-- src/main/java/com/skole/bankapp/
|   |   +-- BankAppApplication.java
|   |   +-- config/
|   |   |   +-- CorsConfig.java
|   |   +-- controller/
|   |   |   +-- AccountController.java
|   |   |   +-- AdminController.java
|   |   |   +-- CurrencyController.java
|   |   |   +-- LoanController.java
|   |   |   +-- UserController.java
|   |   +-- dto/
|   |   |   +-- AccountResponse.java
|   |   |   +-- CurrencyResponse.java
|   |   |   +-- DepositRequest.java
|   |   |   +-- ErrorResponse.java
|   |   |   +-- InterestRequest.java
|   |   |   +-- LoanPayment.java
|   |   |   +-- LoanRequest.java
|   |   |   +-- LoanResponse.java
|   |   |   +-- LoginRequest.java
|   |   |   +-- RegisterRequest.java
|   |   |   +-- TransactionResponse.java
|   |   |   +-- TransferRequest.java
|   |   |   +-- UserResponse.java
|   |   |   +-- WithdrawRequest.java
|   |   +-- exception/
|   |   |   +-- AccountAlreadyExistsException.java
|   |   |   +-- AccountNotFoundException.java
|   |   |   +-- EmailAlreadyExistsException.java
|   |   |   +-- GlobalExceptionHandler.java
|   |   |   +-- InsufficientFundsException.java
|   |   |   +-- InvalidCredentialsException.java
|   |   |   +-- UserNotFoundException.java
|   |   +-- model/
|   |   |   +-- Account.java
|   |   |   +-- Transaction.java
|   |   |   +-- User.java
|   |   +-- repository/
|   |   |   +-- AccountRepository.java
|   |   |   +-- TransactionRepository.java
|   |   |   +-- UserRepository.java
|   |   +-- service/
|   |       +-- AccountService.java
|   |       +-- CurrencyService.java
|   |       +-- LoanService.java
|   |       +-- UserService.java
|   +-- src/main/resources/
|       +-- application.properties
+-- database/
|   +-- docker-compose.yml
|   +-- init.sql
+-- frontend/
    +-- index.html
    +-- dashboard.html
    +-- admin.html
    +-- ka.css
```

---

## 8. REST API oversigt

### Bruger-endpoints (UserController)

| Metode | URL | Beskrivelse | Funktion |
|--------|-----|-------------|----------|
| POST | `/api/users/register` | Opret bruger + konto | F6 |
| POST | `/api/users/login` | Login | F7 |
| POST | `/api/users/logout` | Logout | – |

### Konto-endpoints (AccountController)

| Metode | URL | Beskrivelse | Funktion |
|--------|-----|-------------|----------|
| POST | `/api/accounts` | Opret konto | F8 |
| GET | `/api/accounts/{id}` | Hent saldo | F4 |
| POST | `/api/accounts/{id}/deposit` | Indbetal | F1 |
| POST | `/api/accounts/{id}/withdraw` | Hæv | F2 |
| POST | `/api/accounts/transfer` | Overfør | F3 |
| GET | `/api/accounts/{id}/transactions` | Transaktionshistorik | F5 |

### Admin-endpoints (AdminController)

| Metode | URL | Beskrivelse | Funktion |
|--------|-----|-------------|----------|
| GET | `/api/admin/users` | Alle brugere | – |
| GET | `/api/admin/accounts` | Alle konti | – |
| POST | `/api/admin/accounts/{id}/interest` | Tilskriv rente | F9 |
| GET | `/api/admin/accounts/{id}/transactions` | Transaktioner for konto | – |

### Lån-endpoints (LoanController)

| Metode | URL | Beskrivelse | Funktion |
|--------|-----|-------------|----------|
| POST | `/api/loan/calculate` | Beregn annuitetslån | – |

### Valuta-endpoints (CurrencyController)

| Metode | URL | Beskrivelse | Funktion |
|--------|-----|-------------|----------|
| GET | `/api/currency/convert` | Omregn saldo til valuta | – |

---

## 9. Funktionsoversigt (F1–F9)

| # | Funktion | Klasse | Lag | Beskrivelse |
|---|----------|--------|-----|-------------|
| F1 | `deposit` | AccountService | Service | Indbetal beløb |
| F2 | `withdraw` | AccountService | Service | Hæv beløb |
| F3 | `transfer` | AccountService | Service | Overfør mellem konti |
| F4 | `getBalance` | AccountService | Service | Hent saldo |
| F5 | `getTransactionHistory` | AccountService | Service | Hent transaktioner |
| F6 | `registerUser` | UserService | Service | Opret bruger |
| F7 | `login` | UserService | Service | Login |
| F8 | `createAccount` | AccountService | Service | Opret konto |
| F9 | `calculateInterest` | AccountService | Service | Tilskriv rente (admin) |
