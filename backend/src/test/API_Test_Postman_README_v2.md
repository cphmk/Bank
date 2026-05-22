# API-test i Postman – BankApp

## Formål

Formålet med API-testen var at kontrollere, at BankApp-backendens endpoints virker korrekt gennem Postman. Testene dækker både positive scenarier, hvor en handling forventes at lykkes, og negative scenarier, hvor systemet skal afvise ugyldige input eller ulovlige handlinger.

API-testene er kørt mod den lokale backend:

```text
{{baseUrl}} = http://localhost:8080
```

Postman collectionen bruger environment-variabler, så testene kan køre dynamisk uden at være afhængige af faste database-id’er for testbrugere.

---

## Teststrategi

API-testene er lavet som funktionelle endpoint-tests. Fokus er at validere:

- korrekt HTTP-statuskode
- korrekt response body
- centrale forretningsregler
- fejlbeskeder ved ugyldige handlinger
- at data ændres korrekt efter konto-operationer

Der er kun anvendt `GET` og `POST`, fordi de testede controller-klasser kun eksponerer `GET` og `POST` endpoints. Der findes ingen `DELETE` endpoints i de testede controllers.

---

## Testdata og environment-variabler

Postman opretter en ny testbruger med unik email for at undgå overlap med eksisterende seed-data.

Eksempel:

```json
{
  "name": "Postman User",
  "email": "postman{{$timestamp}}@test.dk",
  "password": "password123"
}
```

Følgende variabler gemmes undervejs:

| Variabel | Formål |
|---|---|
| `userId` | ID på den testbruger, som Postman opretter |
| `userEmail` | Email på den testbruger, som Postman opretter |
| `accountId` | Konto-ID for testbrugerens konto |
| `currentBalance` | Aktuel saldo efter konto-operationer |

Seed-data i databasen bevares som udgangspunkt. Testbrugeren bruges til deposit, withdraw, balance, transfer og interest, så de oprindelige seed-brugere ikke bruges som primær testkonto.

---

## Controllers og endpoints

Følgende controllers/endpoints er dækket af Postman-testene:

### UserController

| Method | Endpoint | Formål |
|---|---|---|
| POST | `/api/users/register` | Opret bruger |
| POST | `/api/users/login` | Login |
| POST | `/api/users/logout` | Logout |

### AccountController

| Method | Endpoint | Formål |
|---|---|---|
| POST | `/api/accounts?userId={id}` | Opret konto |
| GET | `/api/accounts/{id}` | Hent saldo |
| POST | `/api/accounts/{id}/deposit` | Indsæt penge |
| POST | `/api/accounts/{id}/withdraw` | Hæv penge |
| POST | `/api/accounts/transfer` | Overfør penge |
| GET | `/api/accounts/{id}/transactions` | Hent transaktioner |

### AdminController

| Method | Endpoint | Formål |
|---|---|---|
| GET | `/api/admin/users` | Hent alle brugere |
| GET | `/api/admin/accounts` | Hent alle konti |
| POST | `/api/admin/accounts/{id}/interest` | Tilskriv rente |
| GET | `/api/admin/accounts/{id}/transactions` | Hent transaktioner som admin |

### LoanController

| Method | Endpoint | Formål |
|---|---|---|
| POST | `/api/loan/calculate` | Beregn lån |

### CurrencyController

| Method | Endpoint | Formål |
|---|---|---|
| GET | `/api/currency/convert?accountId={id}&currency=EUR` | Valutaomregning |

---

## Oversigt over Postman-tests

| Nr. | Testnavn | Type | Forventet status |
|---:|---|---|---:|
| 01 | Register User - Positive | Positiv | 200 |
| 02 | Register User - Duplicate Email Negative | Negativ | 409 |
| 03 | Register User - Invalid Email Negative | Negativ | 400 |
| 04 | Register User - Short Password Negative | Negativ | 400 |
| 05 | Login User - Positive | Positiv | 200 |
| 06 | Login User - Wrong Password Negative | Negativ | 401 |
| 07 | Logout User - Positive | Positiv | 200 |
| 08 | Create Account - User Not Found Negative | Negativ | 404 |
| 09 | Create Account - User Has An Account Negative | Negativ | 409 |
| 10 | Get Balance - Account Not Found Negative | Negativ | 404 |
| 11 | Get All Accounts - Positive And Save Test AccountId | Positiv/setup | 200 |
| 12 | Get Balance - Positive | Positiv | 200 |
| 13 | Deposit - Positive | Positiv | 200 |
| 14 | Deposit - Invalid Amount Negative | Negativ | 400 |
| 15 | Withdraw - Positive | Positiv | 200 |
| 16 | Withdraw - Insufficient Funds Negative | Negativ | 400 |
| 17 | Get Transactions - Positive | Positiv | 200 |
| 18 | Transfer - Same Account Negative | Negativ | 400 |
| 19 | Transfer - Insufficient Funds Negative | Negativ | 400 |
| 20 | Transfer - Positive | Positiv | 200 |
| 21 | Get Balance After Transfer - Positive | Positiv | 200 |
| 22 | Calculate Interest - Positive | Positiv | 200 |
| 23 | Calculate Interest - Invalid Rate Negative | Negativ | 400 |
| 24 | Calculate Interest - Rate Over 100 Negative | Negativ | 400 |
| 25 | Admin Get All Users - Positive | Positiv | 200 |
| 26 | Admin Get Account Transactions - Positive | Positiv | 200 |
| 27 | Loan Calculate - Positive | Positiv | 200 |
| 28 | Currency Convert - Positive | Positiv | 200 |

---

## Positive testscenarier

De positive tests kontrollerer, at normale brugerflows fungerer:

1. En bruger kan registreres.
2. En bruger kan logge ind.
3. En bruger kan logge ud.
4. Alle konti kan hentes af admin.
5. En konto kan hentes via accountId.
6. Der kan indsættes penge på en konto.
7. Der kan hæves penge fra en konto.
8. Transaktioner kan hentes.
9. En overførsel kan gennemføres mellem to forskellige konti.
10. Saldoen opdateres efter transfer.
11. Rente kan tilskrives en konto.
12. Admin kan hente alle brugere.
13. Admin kan hente transaktioner for en konto.
14. Et lån kan beregnes.
15. Valutaomregning endpointet svarer korrekt.

---

## Negative testscenarier

De negative tests kontrollerer, at systemet afviser ugyldige handlinger:

| Regel | Test |
|---|---|
| En email må ikke bruges to gange | Register User - Duplicate Email Negative |
| Email skal have gyldigt format | Register User - Invalid Email Negative |
| Password må ikke være for kort | Register User - Short Password Negative |
| Login med forkert password skal afvises | Login User - Wrong Password Negative |
| Konto kan ikke oprettes til ukendt bruger | Create Account - User Not Found Negative |
| Bruger må ikke have mere end én konto | Create Account - User Has An Account Negative |
| Ukendt konto kan ikke hentes | Get Balance - Account Not Found Negative |
| Depositbeløb skal være positivt | Deposit - Invalid Amount Negative |
| Man kan ikke hæve mere end saldoen | Withdraw - Insufficient Funds Negative |
| Man kan ikke overføre til samme konto | Transfer - Same Account Negative |
| Man kan ikke overføre mere end saldoen | Transfer - Insufficient Funds Negative |
| Rente skal være positiv | Calculate Interest - Invalid Rate Negative |
| Rente må ikke overstige 100% | Calculate Interest - Rate Over 100 Negative |

---

## Eksempel på assertions i Postman

Eksempel fra en positiv test:

```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response contains correct account balance", function () {
    const json = pm.response.json();

    pm.expect(json.id).to.eql(Number(pm.environment.get("accountId")));
    pm.expect(json.balance).to.exist;
});
```

Eksempel fra en negativ test:

```javascript
pm.test("Status code is 400", function () {
    pm.response.to.have.status(400);
});

pm.test("Response contains invalid amount error", function () {
    const json = pm.response.json();

    pm.expect(json.message).to.eql("Beløb skal være positivt");
});
```

---

## Bemærkning om `userId: null` i balance-response

Ved `GET /api/accounts/{id}` returnerer API’et et `AccountResponse` objekt med `id`, `userId` og `balance`. I denne response er `userId` `null`, fordi controller-metoden kun sætter `id` og `balance`.

Dette påvirker ikke selve balance-testen, fordi endpointets formål er at hente kontoens saldo. Derfor validerer testen kun:

- HTTP status `200`
- korrekt `accountId`
- at `balance` findes

`userId` valideres i stedet i `GET /api/admin/accounts`, hvor alle konti returneres med korrekt `userId`.

---

## Currency fallback

Currency endpointet returnerede en fallback, da ekstern valutaomregning ikke var tilgængelig:

```json
{
  "originalBalance": 105.00,
  "convertedBalance": 105.00,
  "currency": "DKK",
  "rate": null,
  "message": "Valutaomregning er ikke tilgængelig lige nu. Viser saldo i DKK."
}
```

Dette blev accepteret som positiv test, fordi endpointet håndterer situationen stabilt og returnerer `200 OK`.

---

## Konklusion

Postman collectionen dækker alle endpoints i de testede controllers:

- UserController
- AccountController
- AdminController
- LoanController
- CurrencyController

Der er lavet både positive og negative tests. Testene bekræfter, at backendens vigtigste flows virker, og at centrale forretningsregler håndhæves korrekt. Der er ikke lavet DELETE-tests, fordi backend ikke eksponerer DELETE endpoints i de testede controllers.
