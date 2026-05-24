# Stress Test Setup Guide — Locust + IntelliJ + Spring Boot

Denne guide beskriver opsætningen for at få Locust-stresstestene til at virke i projektet.

Projektet består af flere dele:

```text
backend / bankapp  -> Java 17 / Spring Boot / Maven
frontend           -> frontend
stresstest         -> Python 3.12 / Locust
MySQL              -> Docker database
```

Locust-testene ligger i `stresstest`-mappen og tester backend på `http://localhost:8080`.
Locust UI åbnes på `http://localhost:8089`.

---

## 1. Krav før du starter

Sørg for at følgende er installeret:

- Java 17
- IntelliJ IDEA
- Python 3.12
- Docker Desktop
- Locust

Tjek Python i terminalen:

```powershell
python --version
```

Forventet eksempel:

```text
Python 3.12.6
```

---

## 2. Installer Locust

Åbn terminalen i projektet og kør:

```powershell
pip install locust
```

Tjek at Locust virker:

```powershell
python -m locust --version
```

Hvis `locust`-kommandoen ikke virker direkte på Windows, brug altid:

```powershell
python -m locust
```

Det virker selvom `locust.exe` ikke er på PATH.

---

## 3. IntelliJ Python setup

Hvis `locustfile.py` viser fejl som:

```text
No module named 'random'
No module named 'string'
Unresolved reference 'locust'
```

så er det typisk IntelliJ, der ikke har koblet Python korrekt på `stresstest`-mappen.

### 3.1 Tilføj Python SDK

Gå til:

```text
File -> Project Structure -> Platform Settings -> SDKs
```

Klik på `+` og vælg Python SDK.

Vælg Python interpreter:

```text
C:\Python312\python.exe
```

Den skal gerne vises som:

```text
Python 3.12
```

---

## 4. Importér `stresstest` som separat Python module

Dette er vigtigt, fordi backend-projektet kører Java 17, mens stresstestene kører Python.

Gå til:

```text
File -> Project Structure -> Modules
```

Klik på `+` og vælg:

```text
Import Module
```

Vælg mappen:

```text
C:\Users\mahdi\IdeaProjects\SQ_exam_F2026\stresstest
```

Vælg:

```text
Create module from existing sources
```

Når den spørger om SDK/interpreter, vælg:

```text
Python 3.12
C:\Python312\python.exe
```

Til sidst skal der være et separat module:

```text
stresstest -> Python 3.12
```

Backend/Maven skal stadig bruge Java 17:

```text
backend / bankapp -> Java 17
```

---

## 5. Markér `stresstest` som Sources Root

Gå til:

```text
File -> Project Structure -> Modules -> stresstest -> Sources
```

Marker `stresstest`-mappen og klik:

```text
Sources
```

Det gør, at IntelliJ forstår Python-filerne korrekt.

---

## 6. Hvis IntelliJ stadig viser røde imports

Gå til:

```text
File -> Invalidate Caches -> Invalidate and Restart
```

Lad checkboxe være tomme og klik:

```text
Invalidate and Restart
```

Efter restart bør imports som disse virke:

```python
import random
import string
from locust import HttpUser, task, between
```

Hvis terminalen stadig kan køre Locust, men IntelliJ viser rødt, er det kun IntelliJ-indexing der driller — ikke selve testen.

---

## 7. Start nødvendige services

Før Locust kan køre, skal backend og database være startet.

### Start MySQL Docker

Fra projektroden:

```powershell
docker-compose up -d
```

### Start Spring Boot backend

Start `BankAppApplication` i IntelliJ.

Backend skal køre på:

```text
http://localhost:8080
```

Hvis du åbner `http://localhost:8080` og ser en Whitelabel Error Page, er det okay.
Det betyder bare, at backend kører, men at `/` ikke har en route.

---

## 8. Kør Locust fra terminalen

Gå til `stresstest`-mappen:

```powershell
cd C:\Users\mahdi\IdeaProjects\SQ_exam_F2026\stresstest
```

Start en test med den rigtige kommando.

### Load test

```powershell
python -m locust -f locustfile.py,shapes/load.py --host http://localhost:8080
```

### Soak test

```powershell
python -m locust -f locustfile.py,shapes/soak.py --host http://localhost:8080
```

### Spike test

```powershell
python -m locust -f locustfile.py,shapes/spike.py --host http://localhost:8080
```

### Stress test

```powershell
python -m locust -f locustfile.py,shapes/stress.py --host http://localhost:8080
```

Når Locust starter, skal terminalen vise noget ala:

```text
Starting web interface at http://localhost:8089
```

Åbn derefter:

```text
http://localhost:8089
```

---

## 9. Vigtigt om Locust UI og shape-filer

Når du starter Locust med en shape-fil, fx:

```powershell
python -m locust -f locustfile.py,shapes/load.py --host http://localhost:8080
```

så styrer `load.py` selv:

- antal users
- ramp-up
- varighed

Derfor behøver du ikke selv sætte users/ramp-up manuelt i UI.
Du kan bare trykke `START`.

Hvis du vil styre users og ramp-up manuelt i UI, skal du starte uden shape-fil:

```powershell
python -m locust -f locustfile.py --host http://localhost:8080
```

Så kan du selv skrive fx:

```text
Number of users: 10
Ramp up: 1
Host: http://localhost:8080
```

---

## 10. Hvad tester de forskellige tests?

### Load test

Tester normal/forventet belastning og bruges som baseline.

### Soak test

Tester stabilitet over længere tid. Bruges til at opdage memory leaks, connection pool-problemer eller langsom performance over tid.

### Spike test

Tester pludselige trafikstigninger. Bruges til at se om systemet kan håndtere et hurtigt boost i requests og komme stabilt tilbage bagefter.

### Stress test

Presser systemet gradvist hårdere. Bruges til at finde grænsen, hvor systemet begynder at blive langsomt eller fejle.

---

## 11. Hvad skal man kigge efter i Locust?

I Locust UI skal man især kigge på:

```text
# Requests
# Fails
Median response time
95% response time
99% response time
Average response time
Current RPS
Current Failures/s
```

Et godt resultat er typisk:

```text
Fails = 0
Current Failures/s = 0
Response times er stabile
Backend crasher ikke
```

---

## 12. Fejlfinding

### Fejl: Could not find `results/locustfile.py`

Det betyder, at README eller kommandoen bruger forkert sti.

Forkert:

```powershell
python -m locust -f results/locustfile.py,results/shapes/load.py --host http://localhost:8080
```

Korrekt:

```powershell
python -m locust -f locustfile.py,shapes/load.py --host http://localhost:8080
```

### Fejl: Firefox kan ikke forbinde til localhost:8080

Backend kører ikke. Start `BankAppApplication` i IntelliJ.

### Whitelabel Error Page på localhost:8080

Det er okay. Backend kører, men `/` har ingen route.

### Locust UI åbner ikke på localhost:8089

Locust kører ikke endnu. Start Locust med en af kommandoerne ovenfor.

### `RuntimeError: greenlet is being finalized`

Hvis Locust-versionen vises og testen kan starte, kan denne Windows/Python cleanup-warning normalt ignoreres.

---

## 13. Kort eksamensforklaring

Vi bruger Locust til performance- og stresstest af backendens API-endpoints. Testene ligger separat i `stresstest`-mappen og kører med Python 3.12, mens backend stadig kører Java 17/Spring Boot. Locust tester mod den kørende backend på `localhost:8080`, og resultaterne ses i Locust UI på `localhost:8089`. Vi har fire typer tests: load, soak, spike og stress. Load bruges som baseline, soak tester stabilitet over tid, spike tester pludselige trafikstigninger, og stress tester systemets grænse.
