package bankapp.simulations;

import bankapp.scenarios.AdminUserScenario;
import bankapp.scenarios.BankUserScenario;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * SPIKE TEST — Pludselig Trafikeksplosion (~2 min)
 *
 * Opvarmning → pludselig spike → drop → overvåg recovery.
 *   0–30s   → hold 10 samtidige (opvarmning)
 *   30–40s  → SPIKE 10→200 på 10 sek!
 *   40–100s → hold 200 (1 min under pres)
 *   100–110s → drop 200→10 på 10 sek
 *   110–140s → hold 10 (recovery-fase)
 *
 * Stopper automatisk efter ~2.5 min.
 */
public class SpikeTestSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    {
        setUp(
                BankUserScenario.build().injectClosed(
                        constantConcurrentUsers(10).during(30),
                        rampConcurrentUsers(10).to(200).during(10),
                        constantConcurrentUsers(200).during(60),
                        rampConcurrentUsers(200).to(10).during(10),
                        constantConcurrentUsers(10).during(30)
                ),
                AdminUserScenario.build().injectClosed(
                        constantConcurrentUsers(1).during(30),
                        rampConcurrentUsers(1).to(20).during(10),
                        constantConcurrentUsers(20).during(60),
                        rampConcurrentUsers(20).to(1).during(10),
                        constantConcurrentUsers(1).during(30)
                )
        ).protocols(httpProtocol)
         .maxDuration(150);
    }
}
