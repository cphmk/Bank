package bankapp.simulations;

import bankapp.scenarios.AdminUserScenario;
import bankapp.scenarios.BankUserScenario;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * STRESS TEST — Find Bristepunktet (~2.5 min)
 *
 * Trappetrins-stigning af SAMTIDIGE brugere:
 *   0–10s   → ramp 0→50       10–30s  → hold 50
 *   30–40s  → ramp 50→100     40–60s  → hold 100
 *   60–70s  → ramp 100→150    70–90s  → hold 150
 *   90–100s → ramp 150→200    100–120s → hold 200
 *   120–130s → ramp 200→250   130–150s → hold 250
 *   150–160s → ramp 250→300   160–180s → hold 300
 *
 * Stopper automatisk efter ~3 min.
 */
public class StressTestSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://localhost:8080")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    {
        setUp(
                BankUserScenario.build().injectClosed(
                        rampConcurrentUsers(0).to(50).during(10),
                        constantConcurrentUsers(50).during(20),
                        rampConcurrentUsers(50).to(100).during(10),
                        constantConcurrentUsers(100).during(20),
                        rampConcurrentUsers(100).to(150).during(10),
                        constantConcurrentUsers(150).during(20),
                        rampConcurrentUsers(150).to(200).during(10),
                        constantConcurrentUsers(200).during(20),
                        rampConcurrentUsers(200).to(250).during(10),
                        constantConcurrentUsers(250).during(20),
                        rampConcurrentUsers(250).to(300).during(10),
                        constantConcurrentUsers(300).during(20)
                ),
                AdminUserScenario.build().injectClosed(
                        rampConcurrentUsers(0).to(5).during(10),
                        constantConcurrentUsers(5).during(20),
                        rampConcurrentUsers(5).to(10).during(10),
                        constantConcurrentUsers(10).during(20),
                        rampConcurrentUsers(10).to(15).during(10),
                        constantConcurrentUsers(15).during(20),
                        rampConcurrentUsers(15).to(20).during(10),
                        constantConcurrentUsers(20).during(20),
                        rampConcurrentUsers(20).to(25).during(10),
                        constantConcurrentUsers(25).during(20),
                        rampConcurrentUsers(25).to(30).during(10),
                        constantConcurrentUsers(30).during(20)
                )
        ).protocols(httpProtocol)
         .maxDuration(200);
    }
}
