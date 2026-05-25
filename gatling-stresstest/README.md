2# Gatling Stress Tests — Kagerupsømagle Andelskasse

Java-baserede stress tests med **Gatling** — et JVM-alternativ til Locust.
Tester de samme endpoints og brugerscenarier som Locust-versionen.

---

## Forudsætninger

Sørg for at følgende kører:

- **Java 17+** installeret
- **Maven** installeret  
- **MySQL** (Docker): `docker-compose up -d`
- **Spring Boot backend**: kørende på `http://localhost:8080`

---

## Installation

Ingen ekstra installation nødvendig — Maven downloader Gatling automatisk.

Bekræft at Maven virker:

```bash
mvn --version
```

---

## Sådan kører du testene

Åbn en terminal i `gatling-stresstest/`-mappen:

```bash
cd gatling-stresstest
```

### 1. Load Test — Baseline / Normal Trafik

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.LoadTestSimulation
```

**Hvad den gør:**  
Ramp op til 100 brugere over 2 min → hold i 5 min → ramp ned.

**Hvorfor den er vigtig:**  
Etablerer en **baseline** for hvad der er "normalt". Uden denne test ved du ikke om
response-tiderne i de andre tests er gode eller dårlige. Tænk på det som at tage
blodtryk i hvile — du skal kende normalværdien for at opdage problemer.

---

### 2. Soak Test — Langvarig Belastning

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SoakTestSimulation
```

**Hvad den gør:**  
Ramp op til 50 brugere → hold i **30 minutter** → ramp ned.

**Hvorfor den er vigtig:**  
Nogle fejl viser sig først over tid: **memory leaks** (hukommelsesforbrug der langsomt
vokser), **connection pool exhaustion** (database-forbindelser der aldrig frigives),
eller **thread leaks**. Denne test er som at lade bilen køre på motorvejen i en time
for at se om temperaturen stiger.

⚠️ **Denne test tager ~34 minutter!**

---

### 3. Spike Test — Pludselig Trafikeksplosion

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SpikeTestSimulation
```

**Hvad den gør:**  
10 brugere (opvarmning) → EKSPLOSION til 200 brugere → drop til 10 → overvåg recovery.

**Hvorfor den er vigtig:**  
Simulerer virkeligheden: en nyhedsartikel om banken, Black Friday, eller en fejl der
tvinger alle til at logge ind igen. Det vigtige her er ikke bare om systemet overlever
spike'en, men **hvor hurtigt det genopretter sig** bagefter. En applikation der tager
5 minutter om at normalisere sig efter en 2-minutters spike har et problem.

---

### 4. Stress Test — Find Bristepunktet

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.StressTestSimulation
```

**Hvad den gør:**  
Trappetrins-stigning: 50 → 100 → 150 → 200 → 250 → 300 brugere (hvert trin = 60 sek).

**Hvorfor den er vigtig:**  
Finder **den præcise grænse** for hvad systemet kan håndtere. Kig efter:
- **Gradvis degradering**: response-tider stiger jævnt (godt tegn — systemet er forudsigeligt)
- **Cliff effect**: alt er fint ved 200, men ved 250 kollapser alting (farligt!)
- **Flaskehalse**: CPU? Database? Threads? Rapporten viser hvor det knækker.

---

## Rapporter

Efter hver test genererer Gatling en **interaktiv HTML-rapport** med grafer:

```
gatling-stresstest/target/gatling/<simulation-navn>/index.html
```

Åbn den i en browser for at se:
- Response time distribution
- Requests per second over tid
- Fejlprocenter
- Percentiler (p50, p75, p95, p99)

---

## Kør alle tests efter hinanden

```bash
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.LoadTestSimulation && \
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.StressTestSimulation && \
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SpikeTestSimulation && \
mvn gatling:test -Dgatling.simulationClass=bankapp.simulations.SoakTestSimulation
```

**Anbefalet rækkefølge:** Load → Stress → Spike → Soak  
(Start med baseline, find grænsen, test extremer, og soak-test sidst fordi den tager længst tid.)

---

## Filstruktur

```
gatling-stresstest/
├── pom.xml                                      # Maven config med Gatling plugin
├── README.md
└── src/test/java/bankapp/
    ├── scenarios/
    │   ├── BankUserScenario.java                # Normal bruger: register, login, deposit, withdraw osv.
    │   └── AdminUserScenario.java               # Admin bruger: list users, apply interest osv.
    └── simulations/
        ├── LoadTestSimulation.java              # Baseline test
        ├── SoakTestSimulation.java              # Langvarig belastning
        ├── SpikeTestSimulation.java             # Pludselig trafikeksplosion
        └── StressTestSimulation.java            # Find bristepunktet
```

---

## Endpoints der testes

| Endpoint | Metode | Beskrivelse |
|---|---|---|
| `/api/users/register` | POST | Registrer ny bruger |
| `/api/users/login` | POST | Login |
| `/api/users/logout` | POST | Logout |
| `/api/accounts/{id}` | GET | Se kontosaldo |
| `/api/accounts/{id}/deposit` | POST | Indsæt penge |
| `/api/accounts/{id}/withdraw` | POST | Hæv penge |
| `/api/accounts/{id}/transactions` | GET | Transaktionshistorik |
| `/api/loan/calculate` | POST | Beregn lån |
| `/api/admin/users` | GET | Liste alle brugere |
| `/api/admin/accounts` | GET | Liste alle konti |
| `/api/admin/accounts/{id}/interest` | POST | Tilføj rente |
| `/api/admin/accounts/{id}/transactions` | GET | Transaktioner (admin) |

> `/api/currency/convert` er **udeladt** — den kalder et eksternt API og bør ikke load testes.

---

## Gatling vs. Locust — Hurtig Sammenligning

| | Gatling | Locust |
|---|---|---|
| **Sprog** | Java (kører på JVM) | Python |
| **Rapporter** | Flotte HTML-rapporter ud af boksen | Web UI med live grafer |
| **Performance** | Højere throughput (JVM + async IO) | Lavere overhead per bruger |
| **Integration** | Maven plugin — kører med `mvn` | Kræver `pip install` |
| **Best til** | Java-projekter, CI/CD pipelines | Hurtig prototyping, scripting |
