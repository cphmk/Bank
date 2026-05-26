# Unit Tests - Kørsel af tests

## Mappe

Alle unit tests ligger i backend-mappen:

```
backend/src/test/java/com/skole/bankapp/service/
```

## Kør alle unit tests

Navigér til `backend/`-mappen og kør Maven test-kommandoen:

```bash
cd backend
mvn test
```

Det er Spring Boot med Maven, så `mvn test` finder og kører automatisk alle testklasser i `src/test/`.

## Hvad sker der når man kører `mvn test`?

1. Maven kompilerer projektet (`src/main/java`)
2. Maven kompilerer testklasserne (`src/test/java`)
3. Surefire-pluginet finder alle testklasser og kører dem
4. JaCoCo genererer en coverage-rapport i `backend/target/site/jacoco/`
5. Resultater vises i terminalen og gemmes i `backend/target/surefire-reports/`

## Testklasser i projektet

| Testklasse | Beskrivelse |
|---|---|
| `AccountServiceCreateAccountTest` | Test af oprettelse af konto |
| `AccountServiceDepositTest` | Test af indsætning |
| `AccountServiceWithdrawTest` | Test af hævning |
| `AccountServiceTransferTest` | Test af overførsel |
| `AccountServiceGetBalanceTest` | Test af saldo-forespørgsel |
| `AccountServiceCalculateInterestTest` | Test af renteberegning |
| `AccountServiceTransactionHistoryTest` | Test af transaktionshistorik |
| `UserServiceLoginTest` | Test af login |
| `UserServiceRegisterTest` | Test af brugerregistrering |
| `LoanServiceCalculateLoanTest` | Test af låneberegning |
