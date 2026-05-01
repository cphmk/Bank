# Bank App Arkitektur – Skoleprojekt

## Tech Stack
- **Backend:** Java Spring Boot
- **Database:** MySQL
- **Frontend:** HTML / CSS / JavaScript (Vanilla)
- **Test:** JUnit 5, Mockito, Spring Boot Test

---

## Systemoversigt

```
[ Browser: HTML/CSS/JS ]
        |
        | HTTP REST API
        v
[ Spring Boot Backend ]  ------>  [ ExchangeRate-API (ekstern) ]
        |
        v
[    MySQL Database   ]
```

---

## Features (hold det simpelt)

| Feature | Beskrivelse | Funktion |
|---|---|---|
| Opret bruger | Registrer en ny bankkunde | F6 registerUser |
| Opret konto | Opret bankkonto til bruger (sker automatisk ved registrering) | F8 createAccount |
| Login / Logout | Simpel session | F7 login |
| Se saldo | Vis kontoens nuværende saldo | F4 getBalance |
| Indbetal | Læg penge på konto | F1 deposit |
| Hæv | Tag penge af konto | F2 withdraw |
| Overfør | Send penge mellem to konti | F3 transfer |
| Transaktionshistorik | Vis liste over bevægelser, nyeste først | F5 getTransactionHistory |
| Renteberegning | Beregn og tilføj rente til konto | F9 calculateInterest |
| Valutaomregning | Vis saldo omregnet til USD/EUR/GBP via ExchangeRate-API | Ekstern API |

---

## Pakkestruktur (Spring Boot)

```
src/
└── main/
    └── java/
        └── com/skole/bankapp/
            ├── controller/       <- REST endpoints
            │   ├── UserController.java
            │   └── AccountController.java
            ├── service/          <- Forretningslogik (testes her)
            │   ├── UserService.java
            │   └── AccountService.java
            ├── repository/       <- JPA / DB-adgang
            │   ├── UserRepository.java
            │   └── AccountRepository.java
            ├── model/            <- Entiteter
            │   ├── User.java
            │   ├── Account.java
            │   └── Transaction.java
            └── BankAppApplication.java
```

---

## Database – Simple tabeller

```sql
-- Bruger
CREATE TABLE users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100),
    email    VARCHAR(100) UNIQUE,
    password VARCHAR(255)
);

-- Konto (én per bruger for simpelhed)
CREATE TABLE accounts (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    balance DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Transaktioner
CREATE TABLE transactions (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id  BIGINT,
    type        ENUM('DEPOSIT','WITHDRAWAL','TRANSFER'),
    amount      DECIMAL(10,2),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);
```

---

## REST API Endpoints

| Method | URL | Beskrivelse | Funktion |
|---|---|---|---|
| POST | `/api/users/register` | Opret bruger | F6 registerUser |
| POST | `/api/users/login` | Login | F7 login |
| POST | `/api/users/logout` | Logout | US-03 |
| POST | `/api/accounts` | Opret bankkonto til bruger | F8 createAccount |
| GET | `/api/accounts/{id}` | Hent kontosaldo | F4 getBalance |
| POST | `/api/accounts/{id}/deposit` | Indbetal | F1 deposit |
| POST | `/api/accounts/{id}/withdraw` | Hæv | F2 withdraw |
| POST | `/api/accounts/transfer` | Overfør mellem konti | F3 transfer |
| GET | `/api/accounts/{id}/transactions` | Transaktionshistorik | F5 getTransactionHistory |
| POST | `/api/accounts/{id}/interest` | Beregn og tilføj rente | F9 calculateInterest |
| GET | `/api/currency/convert` | Valutaomregning (eksternt kald) | US-09 |

---

## Teststruktur (vigtigt for projektet)

```
src/
└── test/
    └── java/
        └── com/skole/bankapp/
            ├── service/
            │   ├── AccountServiceTest.java   <- Unit tests (Mockito)
            │   └── UserServiceTest.java
            └── controller/
                └── AccountControllerTest.java <- Integrationstests
```

### Testtyper

**Unit tests – AccountServiceTest.java (F1, F2, F3, F4, F5, F9)**
- Test at `deposit` øger saldo korrekt
- Test at `withdraw` kaster `InsufficientFundsException` ved manglende dækning
- Test at `transfer` trækker fra afsender og tilføjer til modtager atomisk
- Test at `calculateInterest` beregner korrekt beløb med formel `saldo × (rate / 100)`

**Unit tests – UserServiceTest.java (F6, F7, F8)**
- Test at `registerUser` afviser ugyldig email og for kort password
- Test at `login` kaster `InvalidCredentialsException` ved forkerte oplysninger
- Test at `createAccount` kaster `AccountAlreadyExistsException` hvis konto allerede findes

**Integrationstests – AccountControllerTest.java**
- Test REST endpoints med MockMvc
- Test at database opdateres korrekt ved deposit, withdraw og transfer

**Eksempel på unit test:**
```java
@Test
void shouldIncreaseBalanceOnDeposit() {
    Account account = new Account();
    account.setBalance(new BigDecimal("100.00"));

    accountService.deposit(account, new BigDecimal("50.00"));

    assertEquals(new BigDecimal("150.00"), account.getBalance());
}

@Test
void shouldThrowExceptionWhenInsufficientFunds() {
    Account account = new Account();
    account.setBalance(new BigDecimal("30.00"));

    assertThrows(InsufficientFundsException.class, () ->
        accountService.withdraw(account, new BigDecimal("100.00"))
    );
}
```

---

## Frontend (simpel struktur)

```
frontend/
├── index.html        <- Login side
├── dashboard.html    <- Saldo + handlinger
├── history.html      <- Transaktionshistorik
└── app.js            <- fetch() kald til REST API
```

---

## Ekstern API – ExchangeRate-API

Bruges til at vise brugerens saldo omregnet til en valgt valuta på dashboardet.

- Gratis tier på https://www.exchangerate-api.com
- Backend kalder API'en og returnerer den omregnede saldo til frontend
- Hvis API'en er nede, vises kun DKK-saldo uden fejl for brugeren

Eksempel på kald fra Spring Boot:
```java
// GET https://v6.exchangerate-api.com/v6/{API_KEY}/latest/DKK
// Returnerer kurser for alle valutaer relativt til DKK
```

---

## Projektanbefalinger

Brug Claude Code til at generere:
1. Model-klasserne (User, Account, Transaction)
2. Custom exceptions (AccountNotFoundException, InsufficientFundsException osv.)
3. Service-laget med forretningslogik (F1–F9)
4. JUnit unit tests til hvert service-metode
5. Basis HTML/JS frontend med fetch()-kald til REST API

Hold det simpelt – én konto per bruger, ingen avanceret autentifikation nødvendig til skoleprojekt.
