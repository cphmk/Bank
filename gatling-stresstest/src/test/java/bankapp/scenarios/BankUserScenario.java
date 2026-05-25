package bankapp.scenarios;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.http.HttpRequestActionBuilder;

import java.util.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class BankUserScenario {

    private static final Random RND = new Random();

    private static String randomString(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RND.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private static HttpRequestActionBuilder register() {
        return http("Register")
                .post("/api/users/register")
                .header("Content-Type", "application/json")
                .body(StringBody(session ->
                        "{\"name\":\"Load Test User " + randomString(4) +
                                "\",\"email\":\"" + session.getString("email") +
                                "\",\"password\":\"" + session.getString("password") + "\"}"))
                .check(status().in(200, 201))
                .check(jsonPath("$.id").saveAs("userId"));
    }

    private static HttpRequestActionBuilder login() {
        return http("Login")
                .post("/api/users/login")
                .header("Content-Type", "application/json")
                .body(StringBody(session ->
                        "{\"email\":\"" + session.getString("email") +
                                "\",\"password\":\"" + session.getString("password") + "\"}"))
                .check(status().in(200, 201));
    }

    private static HttpRequestActionBuilder fetchAllAccounts() {
        return http("Find My Account")
                .get("/api/admin/accounts")
                .check(status().is(200))
                .check(jsonPath("$").ofList().saveAs("allAccounts"));
    }

    private static HttpRequestActionBuilder seedDeposit() {
        return http("Seed Deposit")
                .post("/api/accounts/#{accountId}/deposit")
                .header("Content-Type", "application/json")
                .body(StringBody("{\"amount\":10000.00,\"description\":\"Seed deposit\"}"))
                .check(status().in(200, 201));
    }

    private static HttpRequestActionBuilder getBalance() {
        return http("Get Balance")
                .get("/api/accounts/#{accountId}")
                .check(status().is(200));
    }

    private static HttpRequestActionBuilder getTransactions() {
        return http("Get Transactions")
                .get("/api/accounts/#{accountId}/transactions")
                .check(status().is(200));
    }

    private static HttpRequestActionBuilder deposit() {
        return http("Deposit")
                .post("/api/accounts/#{accountId}/deposit")
                .header("Content-Type", "application/json")
                .body(StringBody(session -> {
                    double amount = Math.round((10.0 + RND.nextDouble() * 490.0) * 100.0) / 100.0;
                    return "{\"amount\":" + amount + ",\"description\":\"Test deposit\"}";
                }))
                .check(status().in(200, 201));
    }

    private static HttpRequestActionBuilder withdraw() {
        return http("Withdraw")
                .post("/api/accounts/#{accountId}/withdraw")
                .header("Content-Type", "application/json")
                .body(StringBody(session -> {
                    double amount = Math.round((1.0 + RND.nextDouble() * 49.0) * 100.0) / 100.0;
                    return "{\"amount\":" + amount + ",\"description\":\"Test withdrawal\"}";
                }))
                .check(status().in(200, 201));
    }

    private static HttpRequestActionBuilder calculateLoan() {
        int[] amounts = {50000, 100000, 250000, 500000};
        int[] terms = {5, 10, 15, 20, 30};
        return http("Calculate Loan")
                .post("/api/loan/calculate")
                .header("Content-Type", "application/json")
                .body(StringBody(session -> {
                    int amount = amounts[RND.nextInt(amounts.length)];
                    double rate = Math.round((1.5 + RND.nextDouble() * 6.5) * 100.0) / 100.0;
                    int term = terms[RND.nextInt(terms.length)];
                    return "{\"amount\":" + amount + ",\"annualRatePercent\":" + rate + ",\"termYears\":" + term + "}";
                }))
                .check(status().is(200));
    }

    private static HttpRequestActionBuilder logout() {
        return http("Logout")
                .post("/api/users/logout");
    }

    @SuppressWarnings("unchecked")
    public static ScenarioBuilder build() {
        return scenario("Bank User")
                .exec(session -> session
                        .set("email", randomString(8) + "@loadtest.com")
                        .set("password", "Password123!"))
                .exec(register())
                .exec(login())
                .exec(fetchAllAccounts())
                .exec(session -> {
                    Object userId = session.get("userId");
                    List<Map<String, Object>> accounts = session.getList("allAccounts");
                    if (userId != null && accounts != null) {
                        String userIdStr = userId.toString();
                        for (Map<String, Object> account : accounts) {
                            Object accUserId = account.get("userId");
                            if (accUserId != null && accUserId.toString().equals(userIdStr)) {
                                return session.set("accountId", account.get("id").toString());
                            }
                        }
                    }
                    return session;
                })
                .doIf(session -> session.contains("accountId")).then(
                        exec(seedDeposit())
                                .forever().on(
                                        randomSwitch().on(
                                                percent(30.0).then(exec(getBalance())),
                                                percent(25.0).then(exec(getTransactions())),
                                                percent(20.0).then(exec(deposit())),
                                                percent(12.0).then(exec(withdraw())),
                                                percent(13.0).then(exec(calculateLoan()))
                                        ).pause(1, 3)
                                )
                );
    }
}
