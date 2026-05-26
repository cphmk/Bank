package bankapp.simulations;

import bankapp.scenarios.AdminUserScenario;
import bankapp.scenarios.BankUserScenario;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * LOAD TEST — Baseline / Normal Trafik (~2 min)
 *
 * Ramp op til 100 samtidige brugere, hold stabilt, ramp ned.
 *   0–20s   → ramp 0→50
 *   20–40s  → ramp 50→100
 *   40–100s → hold 100 (1 min stabil baseline)
 *   100–120s → ramp 100→0
 *
 * Stopper automatisk efter ~2 min.
 */
public class LoadTestSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    {
        setUp(
                BankUserScenario.build().injectClosed(
                        rampConcurrentUsers(0).to(50).during(20),
                        rampConcurrentUsers(50).to(100).during(20),
                        constantConcurrentUsers(100).during(60),
                        rampConcurrentUsers(100).to(0).during(20)
                ),
                AdminUserScenario.build().injectClosed(
                        rampConcurrentUsers(0).to(5).during(20),
                        rampConcurrentUsers(5).to(10).during(20),
                        constantConcurrentUsers(10).during(60),
                        rampConcurrentUsers(10).to(0).during(20)
                )
        ).protocols(httpProtocol)
         .maxDuration(130);
    }
}
