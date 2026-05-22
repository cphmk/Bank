# SonarQube – Kagerupsømagle Andelskasse

SonarQube bruges som static testing tool i BankApp-projektet. Formålet er at analysere backend-koden for kodekvalitet, bugs, security issues, code smells, duplicated code og test coverage.

I dette projekt køres SonarQube lokalt i en Docker-container, på samme måde som databasen køres lokalt i Docker.

---

## Placering i projektet

Denne mappe skal ligge i projektroden:

```text
SQ_exam_F2026/
├── backend/
├── database/
├── frontend/
└── SonarQube/
    ├── docker-compose.yml
    └── README.md
```

`database/` bruges til MySQL-containeren.  
`SonarQube/` bruges til SonarQube-containeren.  
`backend/` bruges til Spring Boot/Maven-projektet.

---

## Hvad bruges SonarQube til?

SonarQube scanner kildekoden uden at køre selve applikationen. Det kaldes static code analysis.

SonarQube kan blandt andet vise:

- bugs
- vulnerabilities
- security hotspots
- code smells
- duplicated code
- maintainability
- reliability
- test coverage

I vores projekt bruges SonarQube sammen med JaCoCo.

```text
JaCoCo = genererer code coverage report
SonarQube = læser JaCoCo-rapporten og viser coverage + static analysis i dashboardet
```

---

## Forudsætninger

Før SonarQube kan bruges, skal følgende være installeret:

- Docker Desktop
- Java 17
- Maven
- IntelliJ IDEA
- Backend-projektet skal kunne køre tests med Maven

---

## Start SonarQube

Åbn terminalen i IntelliJ eller en almindelig terminal.

Gå ind i SonarQube-mappen:

```bash
cd SonarQube
```

Start containeren:

```bash
docker-compose up -d
```

eller:

```bash
docker compose up -d
```

Åbn derefter SonarQube i browseren:

```text
http://localhost:9000
```

Første start kan tage et par minutter.

---

## Stop SonarQube

```bash
docker-compose down
```

eller:

```bash
docker compose down
```

Dette stopper containeren, men bevarer SonarQube-data i Docker volumes.

---

## Nulstil SonarQube

Hvis SonarQube skal nulstilles helt, kan volumes slettes:

```bash
docker-compose down -v
docker-compose up -d
```

eller:

```bash
docker compose down -v
docker compose up -d
```

Dette sletter SonarQube-data, projekter, tokens og tidligere analyser.

---

## Login

Åbn:

```text
http://localhost:9000
```

Standard login ved første opstart:

| Felt | Værdi |
|---|---|
| Username | admin |
| Password | admin |

Efter første login bliver man bedt om at ændre password.

---

## Opret projekt i SonarQube

Når du er logget ind i SonarQube:

1. Vælg **Create Project**
2. Vælg **Manually**
3. Project key:

```text
bankapp
```

4. Project display name:

```text
Kagerupsømagle Andelskasse
```

5. Opret projektet
6. Vælg **Locally**
7. Opret/generér en token
8. Kopiér tokenen

Tokenen skal bruges, når Maven sender analysen til SonarQube.

---

## Maven og JaCoCo

Backendens `pom.xml` skal indeholde SonarQube properties og JaCoCo plugin.

Eksempel på properties:

```xml
<properties>
    <java.version>17</java.version>

    <sonar.host.url>http://localhost:9000</sonar.host.url>
    <sonar.projectKey>bankapp</sonar.projectKey>
    <sonar.projectName>Kagerupsømagle Andelskasse</sonar.projectName>
    <sonar.java.coveragePlugin>jacoco</sonar.java.coveragePlugin>
    <sonar.coverage.jacoco.xmlReportPaths>
        ${project.build.directory}/site/jacoco/jacoco.xml
    </sonar.coverage.jacoco.xmlReportPaths>
</properties>
```

Eksempel på JaCoCo plugin:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <executions>
        <execution>
            <id>prepare-agent</id>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>

        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

JaCoCo-rapporten bliver genereret her:

```text
backend/target/site/jacoco/jacoco.xml
```

SonarQube læser denne fil og viser coverage i dashboardet.

---

## Kør analyse fra IntelliJ

Åbn projektet i IntelliJ.

Gå til backend-mappen i terminalen:

```bash
cd backend
```

Kør først tests og generér JaCoCo coverage:

```bash
mvn clean test
```

Kør derefter SonarQube-analyse:

```bash
mvn sonar:sonar -Dsonar.token=DIN_TOKEN_HER
```

Eksempel:

```bash
mvn sonar:sonar -Dsonar.token=sqp_xxxxxxxxxxxxxxxxxxxxxxxxx
```

Hvis du vil køre tests og analyse samlet:

```bash
mvn clean test sonar:sonar -Dsonar.token=DIN_TOKEN_HER
```

---

## Se resultatet i SonarQube

Efter analysen er kørt, åbnes:

```text
http://localhost:9000
```

Vælg projektet:

```text
Kagerupsømagle Andelskasse
```

Her kan man se:

- Quality Gate
- Bugs
- Vulnerabilities
- Security Hotspots
- Code Smells
- Duplications
- Coverage
- Maintainability
- Reliability
- Security

---

## Typisk workflow

```bash
# 1. Start SonarQube
cd SonarQube
docker-compose up -d

# 2. Gå til backend
cd ../backend

# 3. Kør tests og generér JaCoCo report
mvn clean test

# 4. Send analyse til SonarQube
mvn sonar:sonar -Dsonar.token=DIN_TOKEN_HER

# 5. Åbn dashboard
http://localhost:9000
```

---

## Samspil med database-containeren

Database-containeren og SonarQube-containeren er uafhængige af hinanden.

```text
database/      → MySQL database til BankApp
SonarQube/     → SonarQube static analysis server
backend/       → Spring Boot API + tests + JaCoCo
```

Database-containeren bruges til applikationen og API/integrationstest.

SonarQube-containeren bruges til static testing tools og coverage dashboard.

---

## Vigtige noter

- SonarQube kører på port `9000`.
- MySQL kører på port `3306`.
- De to containers konflikter derfor ikke.
- Hvis port `9000` allerede er i brug, skal SonarQube stoppes eller porten ændres.
- SonarQube skal være startet, før `mvn sonar:sonar` køres.
- Tokenen skal ikke pushes offentligt til GitHub.
- Tokenen kan indsættes manuelt i terminalen, når analysen køres.

---

## Troubleshooting

### SonarQube åbner ikke på localhost:9000

Tjek om containeren kører:

```bash
docker ps
```

Tjek logs:

```bash
docker logs bankapp-sonarqube
```

Vent et par minutter. SonarQube kan være langsom ved første opstart.

---

### Maven kan ikke forbinde til SonarQube

Tjek at SonarQube kører:

```text
http://localhost:9000
```

Tjek at `pom.xml` peger på:

```xml
<sonar.host.url>http://localhost:9000</sonar.host.url>
```

---

### Coverage vises ikke i SonarQube

Kør først:

```bash
mvn clean test
```

Tjek at denne fil findes:

```text
target/site/jacoco/jacoco.xml
```

Kør derefter:

```bash
mvn sonar:sonar -Dsonar.token=DIN_TOKEN_HER
```

---

## Kort forklaring til rapporten

SonarQube blev brugt som static testing tool i BankApp-projektet. Værktøjet analyserer kildekoden uden at køre applikationen og rapporterer blandt andet bugs, code smells, duplicated code, vulnerabilities og security hotspots.

JaCoCo blev brugt til code coverage. Når Maven-testene køres, genererer JaCoCo en coverage-rapport. Denne rapport importeres i SonarQube, så coverage-resultatet kan ses sammen med SonarQubes statiske kodeanalyse.

SonarQube blev kørt lokalt i en Docker-container på `localhost:9000`, mens BankApp-databasen kørte separat i en MySQL Docker-container.
