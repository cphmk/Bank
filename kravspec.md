# Kravspecifikation – Bank App

**Version:** 1.1  
**Dato:** 01-05-2026  
**Gruppe:** [Gruppenavn]  

---

## 1. Funktionelle krav

### 1.1 Oversigt over funktioner

| # | Funktion | Klasse | Endpoint |
|---|---|---|---|
| F1 | `deposit` | AccountService | POST `/api/accounts/{id}/deposit` |
| F2 | `withdraw` | AccountService | POST `/api/accounts/{id}/withdraw` |
| F3 | `transfer` | AccountService | POST `/api/accounts/transfer` |
| F4 | `getBalance` | AccountService | GET `/api/accounts/{id}` |
| F5 | `getTransactionHistory` | AccountService | GET `/api/accounts/{id}/transactions` |
| F6 | `registerUser` | UserService | POST `/api/users/register` |
| F7 | `login` | UserService | POST `/api/users/login` |
| F8 | `createAccount` | AccountService | POST `/api/accounts` |
| F9 | `calculateInterest` | AccountService | POST `/api/admin/accounts/{id}/interest` |

Bemærk: Logout (POST `/api/users/logout`) er en simpel sessionsafslutning uden dedikeret servicelogik og er ikke en testbar funktion.

---

### 1.2 Funktionskrav

---

#### F1 – `deposit(accountId, amount)`
**Beskrivelse:** Indbetaler et beløb på en konto.

| | |
|---|---|
| **Input** | `accountId: Long`, `amount: BigDecimal` |
| **Output** | `BigDecimal` – ny saldo |
| **Succes** | Saldo øges med `amount`. Transaktion gemmes. |
| **Fejl** | `amount <= 0` → kast `IllegalArgumentException("Beløb skal være positivt")` |
| **Fejl** | `accountId` ikke fundet → kast `AccountNotFoundException` |

**Eksempler:**

| accountId | amount | Forventet output |
|---|---|---|
| 1 | 500.00 | saldo + 500.00 |
| 1 | 0.00 | IllegalArgumentException |
| 1 | -100.00 | IllegalArgumentException |
| 99 | 200.00 | AccountNotFoundException |

---

#### F2 – `withdraw(accountId, amount)`
**Beskrivelse:** Hæver et beløb fra en konto.

| | |
|---|---|
| **Input** | `accountId: Long`, `amount: BigDecimal` |
| **Output** | `BigDecimal` – ny saldo |
| **Succes** | Saldo reduceres med `amount`. Transaktion gemmes. |
| **Fejl** | `amount <= 0` → kast `IllegalArgumentException("Beløb skal være positivt")` |
| **Fejl** | `amount > saldo` → kast `InsufficientFundsException` |
| **Fejl** | `accountId` ikke fundet → kast `AccountNotFoundException` |

**Eksempler:**

| accountId | saldo | amount | Forventet output |
|---|---|---|---|
| 1 | 1000.00 | 200.00 | 800.00 |
| 1 | 1000.00 | 1000.00 | 0.00 (grænseværdi) |
| 1 | 1000.00 | 1000.01 | InsufficientFundsException |
| 1 | 500.00 | -50.00 | IllegalArgumentException |
| 1 | 500.00 | 0.00 | IllegalArgumentException |

---

#### F3 – `transfer(fromAccountId, toAccountId, amount)`
**Beskrivelse:** Overfører et beløb mellem to konti.

| | |
|---|---|
| **Input** | `fromAccountId: Long`, `toAccountId: Long`, `amount: BigDecimal` |
| **Output** | `void` |
| **Succes** | Beløb trækkes fra afsender og tilføjes modtager. To transaktioner gemmes. |
| **Fejl** | `fromAccountId == toAccountId` → kast `IllegalArgumentException("Kan ikke overføre til samme konto")` |
| **Fejl** | `amount <= 0` → kast `IllegalArgumentException("Beløb skal være positivt")` |
| **Fejl** | Afsender har ikke dækning → kast `InsufficientFundsException` |
| **Fejl** | En af kontiene ikke fundet → kast `AccountNotFoundException` |

**Eksempler:**

| from | to | saldo(from) | amount | Forventet output |
|---|---|---|---|---|
| 1 | 2 | 1000.00 | 300.00 | OK, from=700, to+=300 |
| 1 | 2 | 200.00 | 500.00 | InsufficientFundsException |
| 1 | 1 | 500.00 | 100.00 | IllegalArgumentException |
| 1 | 2 | 500.00 | 0.00 | IllegalArgumentException |

---

#### F4 – `getBalance(accountId)`
**Beskrivelse:** Returnerer den aktuelle saldo på en konto.

| | |
|---|---|
| **Input** | `accountId: Long` |
| **Output** | `BigDecimal` – nuværende saldo |
| **Succes** | Returnerer saldo for kontoen |
| **Fejl** | `accountId` ikke fundet → kast `AccountNotFoundException` |

**Eksempler:**

| accountId | Forventet output |
|---|---|
| 1 (saldo=750.00) | 750.00 |
| 99 (ikke fundet) | AccountNotFoundException |

---

#### F5 – `getTransactionHistory(accountId)`
**Beskrivelse:** Returnerer liste af transaktioner for en konto, nyeste først.

| | |
|---|---|
| **Input** | `accountId: Long` |
| **Output** | `List<Transaction>` – sorteret faldende efter dato |
| **Succes** | Liste returneres (kan være tom) |
| **Fejl** | `accountId` ikke fundet → kast `AccountNotFoundException` |

**Eksempler:**

| accountId | Transaktioner i DB | Forventet output |
|---|---|---|
| 1 | 3 transaktioner | Liste med 3 elementer, nyeste først |
| 2 | 0 transaktioner | Tom liste |
| 99 | – | AccountNotFoundException |

---

#### F6 – `registerUser(name, email, password)`
**Beskrivelse:** Opretter en ny bruger i systemet. En bankkonto med saldo 0 oprettes automatisk via `createAccount` (F8) som en del af registreringsflowet.

| | |
|---|---|
| **Input** | `name: String`, `email: String`, `password: String` |
| **Output** | `User` – det oprettede brugerobjekt |
| **Succes** | Bruger gemmes i DB med hashet password. Konto oprettes automatisk. |
| **Fejl** | `email` allerede i brug → kast `EmailAlreadyExistsException` |
| **Fejl** | `email` har ikke `@` → kast `IllegalArgumentException("Ugyldig email")` |
| **Fejl** | `password` kortere end 6 tegn → kast `IllegalArgumentException("Password for kort")` |
| **Fejl** | `name` er tom streng eller null → kast `IllegalArgumentException("Navn må ikke være tomt")` |

**Eksempler:**

| name | email | password | Forventet output |
|---|---|---|---|
| "Hans" | "hans@bank.dk" | "secret" | User objekt |
| "Hans" | "hans@bank.dk" | "hi" | IllegalArgumentException |
| "Hans" | "hansbankdk" | "secret" | IllegalArgumentException |
| "" | "a@b.dk" | "secret" | IllegalArgumentException |
| "Hans" | (allerede brugt) | "secret" | EmailAlreadyExistsException |

---

#### F7 – `login(email, password)`
**Beskrivelse:** Validerer brugerens login.

| | |
|---|---|
| **Input** | `email: String`, `password: String` |
| **Output** | `User` – den fundne bruger |
| **Succes** | Email og password matcher – returner bruger |
| **Fejl** | Email ikke fundet → kast `InvalidCredentialsException("Ugyldige loginoplysninger")` |
| **Fejl** | Password matcher ikke → kast `InvalidCredentialsException("Ugyldige loginoplysninger")` |

Bemærk: Brug samme fejlbesked for begge fejltyper – man bør ikke afsløre om emailen eksisterer.

**Eksempler:**

| email | password | Forventet output |
|---|---|---|
| "hans@bank.dk" | "secret" | User objekt |
| "ukendt@bank.dk" | "secret" | InvalidCredentialsException |
| "hans@bank.dk" | "forkert" | InvalidCredentialsException |

---

#### F8 – `createAccount(userId)`
**Beskrivelse:** Opretter en ny bankkonto til en eksisterende bruger. Kaldes automatisk af `registerUser` (F6) ved registrering, men kan også kaldes direkte via REST API.

| | |
|---|---|
| **Input** | `userId: Long` |
| **Output** | `Account` – den oprettede konto med saldo 0 |
| **Succes** | Konto oprettes med `balance = 0.00` |
| **Fejl** | `userId` ikke fundet → kast `UserNotFoundException` |
| **Fejl** | Bruger har allerede en konto → kast `AccountAlreadyExistsException` |

**Eksempler:**

| userId | Har konto? | Forventet output |
|---|---|---|
| 1 | Nej | Account med balance=0.00 |
| 1 | Ja | AccountAlreadyExistsException |
| 99 | – | UserNotFoundException |

---

#### F9 – `calculateInterest(accountId, annualRatePercent)`
**Beskrivelse:** Beregner og tilføjer rente til en kontos saldo (simpel rente).

| | |
|---|---|
| **Input** | `accountId: Long`, `annualRatePercent: double` |
| **Output** | `BigDecimal` – rentebeløbet der blev tilføjet |
| **Formel** | `rente = saldo × (rate / 100)` |
| **Succes** | Rente beregnes og lægges til saldo. Transaktion gemmes. |
| **Fejl** | `annualRatePercent <= 0` → kast `IllegalArgumentException("Rente skal være positiv")` |
| **Fejl** | `annualRatePercent > 100` → kast `IllegalArgumentException("Rente må ikke overstige 100%")` |
| **Fejl** | `accountId` ikke fundet → kast `AccountNotFoundException` |

**Eksempler:**

| accountId | saldo | rate | Forventet output |
|---|---|---|---|
| 1 | 1000.00 | 5.0 | 50.00 (ny saldo: 1050.00) |
| 1 | 200.00 | 10.0 | 20.00 (ny saldo: 220.00) |
| 1 | 0.00 | 5.0 | 0.00 (ingen rente) |
| 1 | 1000.00 | 0.0 | IllegalArgumentException |
| 1 | 1000.00 | 110.0 | IllegalArgumentException |
| 99 | – | 5.0 | AccountNotFoundException |

---

### 1.3 Ekstern API – Valutaomregning

**Endpoint:** GET `/api/currency/convert?accountId={id}&currency={kode}`  
**Ekstern service:** ExchangeRate-API (https://www.exchangerate-api.com)

| | |
|---|---|
| **Input** | `accountId: Long`, `currency: String` (fx "USD", "EUR", "GBP") |
| **Output** | `BigDecimal` – saldo omregnet til valgt valuta |
| **Succes** | Backend henter live kurs fra ExchangeRate-API og returnerer omregnet saldo |
| **Fejl** | Ugyldig valutakode → returner fejlbesked til frontend |
| **Fejl** | ExchangeRate-API utilgængelig → returner DKK-saldo med besked om at omregning ikke er tilgængelig |

---

## 2. Ikke-funktionelle krav

### NFR-01 – Pålidelighed
Systemet skal håndtere alle ugyldige inputs uden at crashe. Alle fejlsituationer skal resultere i en meningsfuld fejlbesked til brugeren og en passende exception i backend.

### NFR-02 – Sikkerhed
Passwords må aldrig gemmes i klartekst. Alle passwords skal hashes med BCrypt før persistering i databasen.

### NFR-03 – Testbarhed
Al forretningslogik skal placeres i service-laget og skal kunne unit testes isoleret fra database og HTTP-lag ved brug af Mockito. Ingen forretningslogik må ligge i controllers eller repositories.

### NFR-04 – Korrekthed ved finansielle beregninger
Alle beløb og beregninger skal anvende `BigDecimal` og aldrig `double` eller `float`, for at undgå afrundingsfejl ved finansielle operationer.

### NFR-05 – Brugervenlighed
Fejlbeskeder vist til brugeren skal være forståelige på dansk og må ikke afsløre interne systemdetaljer som stacktraces eller SQL-fejl.

### NFR-06 – Skalerbarhed
Kodestrukturen skal følge en lagdelt arkitektur (controller, service, repository) så det er muligt at udvide systemet uden større omstrukturering.

### NFR-07 – Tilgængelighed af ekstern API
Hvis ExchangeRate-API er utilgængelig, skal applikationen stadig fungere og vise saldoen i DKK. Fejlen fra den eksterne API må ikke påvirke kerneoperationerne (F1–F9).

---

## 3. Custom Exceptions oversigt

| Exception | Bruges i |
|---|---|
| `AccountNotFoundException` | F1, F2, F3, F4, F5, F9 |
| `InsufficientFundsException` | F2, F3 |
| `UserNotFoundException` | F8 |
| `EmailAlreadyExistsException` | F6 |
| `AccountAlreadyExistsException` | F8 |
| `InvalidCredentialsException` | F7 |
