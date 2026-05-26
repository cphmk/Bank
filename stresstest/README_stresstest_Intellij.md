# Stress Testing — Kagerupsømagle Andelskasse

Locust-based stress tests covering all application endpoints except the external Currency Converter API.

---

## Prerequisites

Make sure the following are running before starting any test:

- **MySQL** (Docker): `docker-compose up -d`
- **Spring Boot backend**: running on `http://localhost:8080`

---

## Installation

Install Locust via pip:

```bash
pip install locust
```

Verify the installation:

```bash
python -m locust --version
```

> **Note:** On Windows the `locust` command is often not found in the terminal even after installing.  
> Use `python -m locust` instead — it always works.

---

## Running the Tests

All tests are run from the `stresstest/` directory.  
Open the Locust UI at **http://localhost:8089** after starting.

> When using a shape file, the number of users, ramp-up, and duration are controlled by the selected `shapes/*.py` file.  
> If you want to control users/ramp-up manually in the Locust UI, start only `locustfile.py`:
>
> ```bash
> python -m locust -f locustfile.py --host http://localhost:8080
> ```


### Load Test
Ramps up to 100 users over 2 minutes, holds for 5 minutes, then stops.  
Use this to establish a **baseline** for normal traffic behaviour.

```bash
python -m locust -f locustfile.py,shapes/load.py --host http://localhost:8080
```

---

### Soak Test
Holds 50 users for **30 minutes**.  
Use this to detect **memory leaks**, connection pool exhaustion, or gradual performance degradation over time.

```bash
python -m locust -f locustfile.py,shapes/soak.py --host http://localhost:8080
```

---

### Spike Test
Warm-up at 10 users → sudden spike to 200 users → drops back to 10.  
Use this to test how the application **recovers** from sudden bursts of traffic (e.g. a news mention or holiday rush).

```bash
python -m locust -f locustfile.py,shapes/spike.py --host http://localhost:8080
```

---

### Stress Test
Steps up from 50 to 300 users in increments of 50 every 60 seconds.  
Use this to find the point at which the application starts **degrading or failing**.

```bash
python -m locust -f locustfile.py,shapes/stress.py --host http://localhost:8080
```

---

## File Structure

```
stresstest/
├── shapes/
│   ├── load.py       # Load test shape
│   ├── soak.py       # Soak test shape
│   ├── spike.py      # Spike test shape
│   └── stress.py     # Stress test shape
├── locustfile.py     # User behaviour (BankUser + AdminUser tasks)
└── README.md
```

---

## Endpoints Tested

| Endpoint | Method | Description |
|---|---|---|
| `/api/users/register` | POST | Register new user |
| `/api/users/login` | POST | Login |
| `/api/users/logout` | POST | Logout |
| `/api/accounts/{id}` | GET | Get account balance |
| `/api/accounts/{id}/deposit` | POST | Deposit funds |
| `/api/accounts/{id}/withdraw` | POST | Withdraw funds |
| `/api/accounts/transfer` | POST | Transfer between accounts |
| `/api/accounts/{id}/transactions` | GET | Transaction history |
| `/api/loan/calculate` | POST | Loan payment calculator |
| `/api/admin/users` | GET | List all users |
| `/api/admin/accounts` | GET | List all accounts |
| `/api/admin/accounts/{id}/interest` | POST | Apply interest to account |
| `/api/admin/accounts/{id}/transactions` | GET | Account transactions (admin) |

> `/api/currency/convert` is **excluded** — it calls an external API (ExchangeRate-API) and should not be load tested.

---

## Hardware Note

All components (Locust, Spring Boot, MySQL) run on the same machine during testing.  
Results reflect the application behaviour under local hardware constraints, not a production deployment.  
Recommended user range for local testing: **100–300 concurrent users**.
