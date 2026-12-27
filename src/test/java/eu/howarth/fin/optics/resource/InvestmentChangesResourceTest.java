package eu.howarth.fin.optics.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.ValidatableResponse;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class InvestmentChangesResourceTest {

    // Made-up figures. Flat investments (no growth) so the amounts are exact.
    private static String request(String changes, String extraItems) {
        return """
                {
                  "from": "2026-01", "to": "2026-08", "base": "2026-01", "startingCash": 0,
                  "items": [
                    {"type":"investment","id":"sipp","name":"sipp","description":"","start":"2026-01",
                     "startValue":100000,"annualGrowthRate":0 %s}
                    %s
                  ],
                  "scenarios": []
                }
                """.formatted(changes.isEmpty() ? "" : ",\"changes\":[" + changes + "]", extraItems);
    }

    private static final String CASH_TRANCHE = """
            ,{"type":"investment","id":"cash","name":"cash","description":"","start":"2026-01",
              "startValue":0,"annualGrowthRate":0}
            """;

    // RestAssured reads JSON numbers as Float, which Hamcrest's closeTo (Double) will not take.
    private static Matcher<Number> about(double expected) {
        return new TypeSafeMatcher<>() {
            @Override protected boolean matchesSafely(Number n) { return Math.abs(n.doubleValue() - expected) < 0.01; }
            @Override public void describeTo(Description d) { d.appendText("about " + expected); }
        };
    }

    private static ValidatableResponse post(String body) {
        return given().contentType("application/json").body(body).when().post("/api/projection").then();
    }

    @Test
    void aRequestWithoutChangesBehavesAsBefore() {
        post(request("", "")).statusCode(200)
                .body("nominal.itemPositions.sipp.'2026-08'", about(100000.0))
                .body("nominal.itemFlows.sipp", nullValue());
    }

    @Test
    void aSaleToCashLowersTheItemAndPaysCash() {
        post(request("{\"kind\":\"sale\",\"date\":\"2026-03\",\"amount\":30000}", "")).statusCode(200)
                .body("nominal.itemPositions.sipp.'2026-04'", about(70000.0))
                .body("nominal.itemFlows.sipp.'2026-03'", about(30000.0))
                .body("nominal.cashPosition.'2026-04'", about(30000.0));
    }

    @Test
    void aPercentageSaleIntoAnotherItemMovesTheMoney() {
        post(request("{\"kind\":\"sale\",\"date\":\"2026-03\",\"percent\":25,\"target\":\"cash\"}", CASH_TRANCHE))
                .statusCode(200)
                .body("nominal.itemPositions.sipp.'2026-04'", about(75000.0))
                .body("nominal.itemPositions.cash.'2026-04'", about(25000.0))
                .body("nominal.cashPosition.'2026-04'", about(0.0));
    }

    @Test
    void aDrawdownChangeSetsTheNewMonthlyAmount() {
        post(request("{\"kind\":\"drawdown\",\"date\":\"2026-03\",\"monthlyDrawdown\":2500}", "")).statusCode(200)
                .body("nominal.itemFlows.sipp.'2026-03'", about(2500.0))
                .body("nominal.itemFlows.sipp.'2026-04'", about(2500.0));
    }

    @Test
    void aSaleWithBothAnAmountAndAPercentageIsRejectedWithTheReason() {
        post(request("{\"kind\":\"sale\",\"date\":\"2026-03\",\"amount\":1,\"percent\":5}", "")).statusCode(400)
                .body("error", containsString("amount or a percentage"));
    }

    @Test
    void anUnknownChangeKindIsRejected() {
        post(request("{\"kind\":\"gift\",\"date\":\"2026-03\",\"amount\":1}", "")).statusCode(400);
    }

    @Test
    void aBadChangeDateIsRejected() {
        post(request("{\"kind\":\"sale\",\"date\":\"March\",\"amount\":1}", "")).statusCode(400)
                .body("error", containsString("March"));
    }

    @Test
    void aLoopOfSalesIsRejected() {
        String backToSipp = """
                ,{"type":"investment","id":"cash","name":"cash","description":"","start":"2026-01",
                  "startValue":10,"annualGrowthRate":0,
                  "changes":[{"kind":"sale","date":"2026-02","amount":1,"target":"sipp"}]}
                """;
        post(request("{\"kind\":\"sale\",\"date\":\"2026-03\",\"amount\":1,\"target\":\"cash\"}", backToSipp))
                .statusCode(400).body("error", containsString("loop"));
    }

    @Test
    void aTargetThatDoesNotExistIsRejected() {
        post(request("{\"kind\":\"sale\",\"date\":\"2026-03\",\"amount\":1,\"target\":\"nowhere\"}", ""))
                .statusCode(400).body("error", containsString("nowhere"));
    }
}
