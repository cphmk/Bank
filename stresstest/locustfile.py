import random
import string
from locust import HttpUser, task, between

KNOWN_ACCOUNT_IDS = []


def random_string(length=8):
    return "".join(random.choices(string.ascii_lowercase, k=length))


class BankUser(HttpUser):
    wait_time = between(1, 3)
    weight = 10

    user_id = None
    account_id = None

    def on_start(self):
        email = f"{random_string()}@loadtest.com"
        password = "Password123!"

        # Register — server automatically creates an account for every new user
        with self.client.post("/api/users/register", json={
            "name": f"Load Test User {random_string(4)}",
            "email": email,
            "password": password,
        }, catch_response=True) as resp:
            if resp.status_code in (200, 201):
                self.user_id = resp.json().get("id")
            else:
                resp.failure(f"Register failed: {resp.status_code}")
                return

        # Login
        with self.client.post("/api/users/login", json={
            "email": email,
            "password": password,
        }, catch_response=True) as resp:
            if resp.status_code not in (200, 201):
                resp.failure(f"Login failed: {resp.status_code}")
                return

        # Find the account auto-created during registration.
        # /api/admin/accounts has no auth guard in this application.
        if self.user_id:
            with self.client.get(
                    "/api/admin/accounts",
                    catch_response=True,
                    name="/api/admin/accounts [setup]",
            ) as resp:
                if resp.status_code == 200:
                    accounts = resp.json()
                    my_account = next(
                        (a for a in accounts if a.get("userId") == self.user_id),
                        None,
                    )
                    if my_account:
                        self.account_id = my_account.get("id")
                        KNOWN_ACCOUNT_IDS.append(self.account_id)
                        # Seed balance so withdrawals don't immediately fail
                        self.client.post(
                            f"/api/accounts/{self.account_id}/deposit",
                            json={"amount": 10000.00, "description": "Seed deposit"},
                            name="/api/accounts/[id]/deposit",
                        )

    def on_stop(self):
        if self.account_id in KNOWN_ACCOUNT_IDS:
            KNOWN_ACCOUNT_IDS.remove(self.account_id)
        self.client.post("/api/users/logout")

    @task(5)
    def get_balance(self):
        if self.account_id:
            self.client.get(
                f"/api/accounts/{self.account_id}",
                name="/api/accounts/[id]",
            )

    @task(4)
    def get_transactions(self):
        if self.account_id:
            self.client.get(
                f"/api/accounts/{self.account_id}/transactions",
                name="/api/accounts/[id]/transactions",
            )

    @task(3)
    def deposit(self):
        if self.account_id:
            self.client.post(
                f"/api/accounts/{self.account_id}/deposit",
                json={"amount": round(random.uniform(10.0, 500.0), 2), "description": "Test deposit"},
                name="/api/accounts/[id]/deposit",
            )

    @task(2)
    def withdraw(self):
        if self.account_id:
            self.client.post(
                f"/api/accounts/{self.account_id}/withdraw",
                json={"amount": round(random.uniform(1.0, 50.0), 2), "description": "Test withdrawal"},
                name="/api/accounts/[id]/withdraw",
            )

    @task(1)
    def transfer(self):
        if self.account_id and len(KNOWN_ACCOUNT_IDS) >= 2:
            target_id = random.choice([a for a in KNOWN_ACCOUNT_IDS if a != self.account_id])
            self.client.post("/api/accounts/transfer", json={
                "fromAccountId": self.account_id,
                "toAccountId": target_id,
                "amount": round(random.uniform(1.0, 20.0), 2),
                "description": "Load test transfer",
            })

    @task(2)
    def calculate_loan(self):
        self.client.post("/api/loan/calculate", json={
            "amount": random.choice([50000, 100000, 250000, 500000]),
            "annualRatePercent": round(random.uniform(1.5, 8.0), 2),
            "termYears": random.choice([5, 10, 15, 20, 30]),
        })


class AdminUser(HttpUser):
    """
    Exercises admin-only endpoints.
    No role-based access control exists in this app, so any registered
    user session can reach /api/admin/**. AdminUser registers and logs
    in as a normal user, then drives the admin endpoints.
    """
    wait_time = between(2, 5)
    weight = 1

    logged_in = False

    def on_start(self):
        email = f"admin_{random_string()}@loadtest.com"
        password = "Password123!"

        self.client.post("/api/users/register", json={
            "name": f"Admin Tester {random_string(4)}",
            "email": email,
            "password": password,
        })
        with self.client.post("/api/users/login", json={
            "email": email,
            "password": password,
        }, catch_response=True) as resp:
            if resp.status_code == 200:
                self.logged_in = True
            else:
                resp.failure(f"Admin login failed: {resp.status_code}")

    def on_stop(self):
        self.client.post("/api/users/logout")

    @task(3)
    def list_users(self):
        if self.logged_in:
            self.client.get("/api/admin/users")

    @task(3)
    def list_accounts(self):
        if self.logged_in:
            self.client.get("/api/admin/accounts")

    @task(1)
    def apply_interest(self):
        if self.logged_in and KNOWN_ACCOUNT_IDS:
            account_id = random.choice(KNOWN_ACCOUNT_IDS)
            self.client.post(
                f"/api/admin/accounts/{account_id}/interest",
                json={"annualRatePercent": round(random.uniform(1.0, 5.0), 2)},
                name="/api/admin/accounts/[id]/interest",
            )

    @task(2)
    def get_account_transactions_admin(self):
        if self.logged_in and KNOWN_ACCOUNT_IDS:
            account_id = random.choice(KNOWN_ACCOUNT_IDS)
            self.client.get(
                f"/api/admin/accounts/{account_id}/transactions",
                name="/api/admin/accounts/[id]/transactions",
            )