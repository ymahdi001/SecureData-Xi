package fr.univ.pd2s.performance.scenarios;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.util.List;
import java.util.Random;

import static io.gatling.javaapi.core.CoreDsl.atOnceUsers;
import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;
import static io.gatling.javaapi.core.CoreDsl.repeat;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class ConcurrentSearchSimulation extends Simulation {

    private static final Random RANDOM = new Random();
    private static final List<String> TAGS = List.of("perf", "test", "secure", "index");

    private final String baseUrl = System.getProperty("TARGET_URL", "http://localhost:8080");

    private final HttpProtocolBuilder httpProtocol = http
        .baseUrl(baseUrl)
        .acceptHeader("application/json")
        .contentTypeHeader("application/json");

    private static String fetchBody(String tag) {
        return "{\"tag\":\"" + tag + "\"}";
    }

    private final ChainBuilder searchFlow = repeat(20).on(
        exec(session -> {
            String tag = TAGS.get(RANDOM.nextInt(TAGS.size()));
            return session.set("fetchBody", fetchBody(tag));
        })
            .exec(
                http("concurrent-search")
                    .post("/api/fetch")
                    .body(StringBody("#{fetchBody}"))
                    .check(status().is(200))
            )
                .pause(80, 200)
    );

    private final ScenarioBuilder scenarioSearch = scenario("Concurrent Search")
        .exec(searchFlow);

    {
        setUp(
            scenarioSearch.injectOpen(
                atOnceUsers(5),
                rampUsers(10).during(15),
                constantUsersPerSec(12).during(20),
                constantUsersPerSec(25).during(20),
                constantUsersPerSec(40).during(20)
            )
        ).protocols(httpProtocol)
            .maxDuration(90);
    }
}
