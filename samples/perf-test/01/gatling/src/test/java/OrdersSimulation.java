import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import java.time.Duration;

public class OrdersSimulation extends Simulation {
    ScenarioBuilder scenario = scenario("営業")
            .exec(http("受注一覧").get("/orders")
                    .check(status().is(200), substring("受注一覧").exists()));   // 中身も見る

    {
        setUp(scenario.injectOpen(constantUsersPerSec(20).during(Duration.ofSeconds(10))))   // 1 秒に 20 人ずつ来る
                .protocols(http.baseUrl("http://127.0.0.1:18098"))
                // 目標。届かなければ、CI を失敗させる
                .slos(
                        slo.requests().responseTime().percentile(95).lte(300),
                        slo.requests().errorRatio().lte(1));
    }
}
