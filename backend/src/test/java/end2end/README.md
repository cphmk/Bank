# E2E Tests

End-to-end UI tests built with Playwright and TestNG using a Page Object Model structure.

## Prerequisites
- The frontend running on `http://localhost:3000`
- The backend running on `http://localhost:8080`

## Structure
- `base/` — `PlaywrightFactory` (ThreadLocal browser lifecycle) and `BaseTest` (shared setup/teardown)
- `pages/` — Page Object Model classes (`AuthPage`, `DashboardPage`, `AdminPage`)
- `tests/` — One test class per feature (`LoginTest`, `DepositTest`, etc.)

## Running the tests
Run the full suite via Maven:
```bash
mvn test
```
Or right-click `testng.xml` in IntelliJ and select **Run**.

## Parallelism
Thread count is configured in `testng.xml` via `thread-count`. Each thread gets its own browser instance via `DriverManager`.
