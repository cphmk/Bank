# Backend – Kagerupsømagle Andelskasse

Spring Boot REST API med MySQL.

## Forudsætninger

- Java 17+
- Maven
- MySQL kørende (se `../database/`)

## Kør

```bash
mvn spring-boot:run
```

Kører på **http://localhost:8080**

## API Endpoints

### Brugere
| Method | URL | Beskrivelse |
|---|---|---|
| POST | `/api/users/register` | Opret bruger |
| POST | `/api/users/login` | Log ind |
| POST | `/api/users/logout` | Log ud |

### Konti
| Method | URL | Beskrivelse |
|---|---|---|
| POST | `/api/accounts` | Opret konto |
| GET | `/api/accounts/{id}` | Hent saldo |
| POST | `/api/accounts/{id}/deposit` | Indbetal |
| POST | `/api/accounts/{id}/withdraw` | Hæv |
| POST | `/api/accounts/transfer` | Overfør |
| GET | `/api/accounts/{id}/transactions` | Transaktionshistorik |
| POST | `/api/accounts/{id}/interest` | Beregn rente |

### Valuta
| Method | URL | Beskrivelse |
|---|---|---|
| GET | `/api/currency/convert?accountId={id}&currency={kode}` | Omregn saldo |

## Tests

### Unit- og integrationstests

```bash
mvn clean test -Dspring.profiles.active=test
```

### End-to-end tests (Playwright + TestNG)

```bash
mvn clean test -Pe2e
```

Kræver kørende backend og frontend.

## Konfiguration

Se `src/main/resources/application.properties` for DB-forbindelse og API-nøgle.
