package fr.univ.pd2s.performance.scenarios;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.util.Random;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.exitHereIfFailed;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;
import static io.gatling.javaapi.core.CoreDsl.repeat;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class DataInjectionSimulation extends Simulation {

    private static final Random RANDOM = new Random();

    private final String baseUrl = System.getProperty("TARGET_URL", "http://localhost:8080");

    private final HttpProtocolBuilder httpProtocol = http
        .baseUrl(baseUrl)
        .acceptHeader("application/json")
        .contentTypeHeader("application/json");

    private static String randomAlphaNumeric(int size) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private static String payload(String userId) {
        String data = randomAlphaNumeric(128);
        String tag = "perf-" + userId;

        return "{"
            + "\"listNonEncryptedData\":[{"
            + "\"content\":\"" + data + "\","
            + "\"source\":\"gatling\""
            + "}],"
            + "\"tag\":\"" + tag + "\""
            + "}";
    }

    private static String loginBody() {
        return "{"
            + "\"username\":\"admin\","
            + "\"password\":\"adminpass\""
            + "}";
    }

    private final ChainBuilder authenticate =
        exec(session -> session.set("loginBody", loginBody()))
            .exec(
                http("login-user")
                    .post("/api/auth/login")
                    .body(StringBody("#{loginBody}"))
                    .check(status().is(200))
                    .check(jsonPath("$.token").saveAs("token"))
            );

    private final ChainBuilder injectData = repeat(10).on(
        exec(session -> session.set("body", payload(Long.toString(session.userId()))))
            .exec(
                http("inject-encrypted-data")
                    .post("/api/deposit")
                    .header("Authorization", "Bearer #{token}")
                    .body(StringBody("#{body}"))
                    .check(status().is(202))
            )
                .pause(50, 150)
    );

    private final ScenarioBuilder scenarioInject = scenario("Massive Data Injection")
        .exec(authenticate)
        .exec(exitHereIfFailed())
        .exec(injectData);

    {
        setUp(
            scenarioInject.injectOpen(
                rampUsers(10).during(15),
                constantUsersPerSec(8).during(20),
                constantUsersPerSec(15).during(20),
                constantUsersPerSec(25).during(20)
            )
        ).protocols(httpProtocol)
            .maxDuration(90);
    }
}
