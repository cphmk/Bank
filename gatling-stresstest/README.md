    # Gatling Load Testing i Java

Stress tests til Kagerupsømagle Andelskasse backend. Skrevet i Java med Gatling 3.11 og køres via Maven.

## Forudsætninger

- Java 17+
- Maven
- MySQL-databasen kørende (via Docker Compose)
- Spring Boot backend kørende på `http://localhost:8080`

## Kør testene

Naviger til mappen:

```bash
cd gatling-stresstest
```

### Load Test (ca. 2 min)

Baseline-test. Ramp op til 100 samtidige brugere, hold stabilt i 1 minut, ramp ned.

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.LoadTestSimulation
```
For Windows:
```bash
mvn gatling:test "-Dgatling.simulationClass=bankapp.simulations.LoadTestSimulation"
```

### Stress Test (ca. 3 min)

Trappetrins-stigning fra 50 til 300 samtidige brugere i trin af 50. Finder bristepunktet.

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.StressTestSimulation
```

For Windows:
```bash
mvn gatling:test "-Dgatling.simulationClass=bankapp.simulations.StressTestSimulation"
```

### Spike Test (ca. 2.5 min)

10 samtidige brugere som opvarmning, pludselig spike til 200, drop til 10, recovery-fase.

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SpikeTestSimulation
```

For Windows:
```bash
mvn gatling:test "-Dgatling.simulationClass=bankapp.simulations.SpikeTestSimulation"
```

### Soak Test (ca. 5.5 min)

50 samtidige brugere holdt konstant i 5 minutter. Afslører memory leaks og connection pool exhaustion.

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SoakTestSimulation
```

For Windows
```bash
mvn gatling:test "-Dgatling.simulationClass=bankapp.simulations.SoakTestSimulation"
```

### Kør alle tests i rækkefølge

Anbefalet rækkefølge: Load, Stress, Spike, Soak.

**Mac / Linux (bash):**

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.LoadTestSimulation && \
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.StressTestSimulation && \
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SpikeTestSimulation && \
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SoakTestSimulation
```

**Windows (PowerShell):**

```powershell
mvn gatling:test '-Dgatling.simulationClass=bankapp.simulations.LoadTestSimulation'; if ($LASTEXITCODE -eq 0) { `
mvn gatling:test '-Dgatling.simulationClass=bankapp.simulations.StressTestSimulation' }; if ($LASTEXITCODE -eq 0) { `
mvn gatling:test '-Dgatling.simulationClass=bankapp.simulations.SpikeTestSimulation' }; if ($LASTEXITCODE -eq 0) { `
mvn gatling:test '-Dgatling.simulationClass=bankapp.simulations.SoakTestSimulation' }
```

## Rapporter

Hver test genererer en HTML-rapport med grafer (response times, requests/sec, fejlprocenter, percentiler).

Rapporten ligger i:

```
gatling-stresstest/target/gatling/<simulations-navn>-<timestamp>/index.html
```

Mappenavnet indeholder et timestamp, så hver kørsel får sin egen mappe. Den seneste kørsel har det højeste timestamp.

## Oprydning af testdata

Testene opretter brugere med email-domænet `@loadtest.com`. Efter kørsel bør testdata fjernes fra databasen.

Åbn `cleanup.sql` i MySQL Workbench og kør den mod `bankapp`-databasen. Scriptet sletter alle brugere, konti og transaktioner tilknyttet test-emails (`@loadtest.com`, `@test.dk`, `@email.dk`).

## Hvad testes

Hver test kører to scenarier parallelt: en normal bruger og en admin-bruger.

**Bank User:** register, login, deposit, withdraw, get balance, get transactions, calculate loan.

**Admin User:** register, login, list users, list accounts, apply interest, get transactions.

## Filstruktur

```
gatling-stresstest/
  pom.xml
  cleanup.sql
  README.md
  src/test/java/bankapp/
    scenarios/
      BankUserScenario.java
      AdminUserScenario.java
    simulations/
      LoadTestSimulation.java
      StressTestSimulation.java
      SpikeTestSimulation.java
      SoakTestSimulation.java
```
