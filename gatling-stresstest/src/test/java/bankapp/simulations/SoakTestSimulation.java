package bankapp.simulations;

import bankapp.scenarios.AdminUserScenario;
import bankapp.scenarios.BankUserScenario;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * SOAK TEST — Langvarig Belastning (~5 min)
 *
 * Moderat belastning over længere tid for at finde memory leaks,
 * connection pool exhaustion og gradvis degradering.
 *   0–20s   → ramp 0→50
 *   20–300s → hold 50 samtidige i ~5 min
 *   300–320s → ramp 50→0
 *
 * Stopper automatisk efter ~5.5 min.
 */
public class SoakTestSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    {
        setUp(
                BankUserScenario.build().injectClosed(
                        rampConcurrentUsers(0).to(50).during(20),
                        constantConcurrentUsers(50).during(280),
                        rampConcurrentUsers(50).to(0).during(20)
                ),
                AdminUserScenario.build().injectClosed(
                        rampConcurrentUsers(0).to(5).during(20),
                        constantConcurrentUsers(5).during(280),
                        rampConcurrentUsers(5).to(0).during(20)
                )
        ).protocols(httpProtocol)
         .maxDuration(330);
    }
}
