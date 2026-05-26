package bankapp.scenarios;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.http.HttpRequestActionBuilder;

import java.util.*;
import java.util.stream.Collectors;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class AdminUserScenario {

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
        return http("Admin Register")
                .post("/api/users/register")
                .header("Content-Type", "application/json")
                .body(StringBody(session ->
                        "{\"name\":\"Admin Tester " + randomString(4) +
                                "\",\"email\":\"" + session.getString("email") +
                                "\",\"password\":\"" + session.getString("password") + "\"}"))
                .check(status().in(200, 201));
    }

    private static HttpRequestActionBuilder login() {
        return http("Admin Login")
                .post("/api/users/login")
                .header("Content-Type", "application/json")
                .body(StringBody(session ->
                        "{\"email\":\"" + session.getString("email") +
                                "\",\"password\":\"" + session.getString("password") + "\"}"))
                .check(status().is(200));
    }

    private static HttpRequestActionBuilder fetchUsers() {
        return http("List Users")
                .get("/api/admin/users")
                .check(status().is(200))
                .check(jsonPath("$").ofList().saveAs("allUsers"));
    }

    private static HttpRequestActionBuilder fetchAccounts() {
        return http("List Accounts")
                .get("/api/admin/accounts")
                .check(status().is(200))
                .check(jsonPath("$").ofList().saveAs("allAccounts"));
    }

    private static HttpRequestActionBuilder listUsers() {
        return http("List Users")
                .get("/api/admin/users")
                .check(status().is(200));
    }

    private static HttpRequestActionBuilder listAccounts() {
        return http("List Accounts")
                .get("/api/admin/accounts")
                .check(status().is(200));
    }

    private static HttpRequestActionBuilder applyInterest() {
        return http("Apply Interest")
                .post("/api/admin/accounts/#{testAccountId}/interest")
                .header("Content-Type", "application/json")
                .body(StringBody(session -> {
                    double rate = Math.round((1.0 + RND.nextDouble() * 4.0) * 100.0) / 100.0;
                    return "{\"annualRatePercent\":" + rate + "}";
                }))
                .check(status().in(200, 201));
    }

    private static HttpRequestActionBuilder getAccountTransactions() {
        return http("Admin Get Transactions")
                .get("/api/admin/accounts/#{testAccountId}/transactions")
                .check(status().is(200));
    }

    @SuppressWarnings("unchecked")
    private static io.gatling.javaapi.core.ChainBuilder pickRandomTestAccount() {
        return exec(session -> {
            List<Map<String, Object>> users = session.getList("allUsers");
            List<Map<String, Object>> accounts = session.getList("allAccounts");
            if (users == null || accounts == null) return session;

            Set<String> loadtestUserIds = users.stream()
                    .filter(u -> {
                        Object email = u.get("email");
                        return email != null && email.toString().endsWith("@loadtest.com");
                    })
                    .map(u -> u.get("id").toString())
                    .collect(Collectors.toSet());

            List<String> testAccountIds = accounts.stream()
                    .filter(a -> {
                        Object userId = a.get("userId");
                        return userId != null && loadtestUserIds.contains(userId.toString());
                    })
                    .map(a -> a.get("id").toString())
                    .collect(Collectors.toList());

            if (!testAccountIds.isEmpty()) {
                String picked = testAccountIds.get(RND.nextInt(testAccountIds.size()));
                return session.set("testAccountId", picked);
            }
            return session;
        });
    }

    @SuppressWarnings("unchecked")
    private static io.gatling.javaapi.core.ChainBuilder refreshTestAccounts() {
        return exec(fetchUsers())
                .exec(fetchAccounts())
                .exec(pickRandomTestAccount());
    }

    public static ScenarioBuilder build() {
        return scenario("Admin User")
                .exec(session -> session
                        .set("email", "admin_" + randomString(8) + "@loadtest.com")
                        .set("password", "Password123!"))
                .exec(register())
                .exec(login())
                .pause(5)
                .exec(refreshTestAccounts())
                .forever().on(
                        randomSwitch().on(
                                percent(35.0).then(exec(listUsers())),
                                percent(35.0).then(exec(listAccounts())),
                                percent(15.0).then(
                                        doIf(session -> session.contains("testAccountId"))
                                                .then(exec(refreshTestAccounts())
                                                        .exec(applyInterest()))
                                ),
                                percent(15.0).then(
                                        doIf(session -> session.contains("testAccountId"))
                                                .then(exec(refreshTestAccounts())
                                                        .exec(getAccountTransactions()))
                                )
                        ).pause(2, 5)
                );
    }
}
