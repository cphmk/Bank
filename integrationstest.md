# Integrationstests - Designvalg og Forklaring

## Mappe

Integrationstests ligger i:

```
backend/src/test/java/integrationtest/
```

## Valg af H2 In-Memory Database til Tests

### Hvad er H2 in-memory?

H2 er en letvægts-database skrevet i Java, der kan køre **helt i RAM**. Den kræver ingen Docker-container, ingen installation og ingen konfiguration af netværk. Databasen oprettes når testen starter og forsvinder når testen er færdig.

### Problemet vi løste

Integrationstestene bruger en `@BeforeEach`-metode der sletter alt data i databasen for at sikre et rent udgangspunkt:

```java
@BeforeEach
void cleanDatabase() {
    transactionRepository.deleteAll();
    accountRepository.deleteAll();
    userRepository.deleteAll();
}
```

Hvis testene kører mod den samme MySQL-database som applikationen, sletter de al seed-data (Admin Hansen, Hans Jensen, Mette Nielsen osv.). Det er et klassisk problem med **manglende isolation** mellem test- og produktionsmiljø.

### Løsningen

Vi har oprettet en separat `application.properties` i `src/test/resources/` der konfigurerer Spring Boot til at bruge H2 in-memory i stedet for MySQL når tests køres:

```properties
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
```

- `h2:mem:testdb` — databasen lever kun i RAM
- `create-drop` — Hibernate opretter tabeller ved opstart og sletter dem ved nedlukning
- Spring Boot prioriterer automatisk `src/test/resources/application.properties` over `src/main/resources/application.properties` under testkørsel

### Hvorfor er testene stadig valide?

Dette er et bevidst designvalg baseret på **hvad vi tester**:

1. **Vi tester service-lagets forretningslogik** — at deposit opdaterer saldo korrekt, at transfer trækker fra én konto og lægger til en anden, at insufficient funds kaster den rigtige exception. Denne logik er **database-agnostisk**.

2. **Vi bruger JPA/Hibernate som abstraktionslag.** Vores kode skriver ikke rå SQL. Vi bruger Spring Data JPA repositories (`save()`, `findById()`, `deleteAll()` osv.), som genererer SQL baseret på den konfigurerede dialekt. Hibernate oversætter de samme Java-kald til korrekt SQL for både MySQL og H2.

3. **Vi bruger ingen MySQL-specifikke features.** Vores entiteter bruger standard JPA-annotationer og standard SQL-typer (`BIGINT`, `DECIMAL`, `VARCHAR`, `ENUM`, `TIMESTAMP`). Der er ingen stored procedures, MySQL-specifikke funktioner eller databasespecifik SQL.

4. **H2 implementerer samme SQL-standard** som MySQL for de operationer vi bruger (INSERT, SELECT, UPDATE, DELETE med standard typer).

### Hvornår ville H2 IKKE være tilstrækkeligt?

H2 ville ikke være et gyldigt valg hvis vi:

- Testede MySQL-specifikke SQL-funktioner eller syntaks
- Brugte stored procedures eller triggers
- Testede performance eller concurrency-egenskaber ved databasen
- Brugte rå SQL-queries med MySQL-specifik dialekt

I de tilfælde ville man i stedet bruge **Testcontainers** til at spinne en ægte MySQL op i Docker under testen.

## Testklasser

| Testklasse | Beskrivelse |
|---|---|
| `AccountServiceIntegrationTest` | Integrationstest af AccountService med fuld Spring-kontekst og H2-database |

## Kørsel

Integrationstests køres sammen med unit tests via:

```bash
cd backend
mvn test
```
