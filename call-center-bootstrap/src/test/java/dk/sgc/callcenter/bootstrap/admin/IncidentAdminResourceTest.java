package dk.sgc.callcenter.bootstrap.admin;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class IncidentAdminResourceTest {

    private static final String ADMIN_KEY = "test-admin-key";
    private static final String WEBHOOK_SECRET = "test-secret";

    @Test
    void firingWebhookCreatesIncidentVisibleInAdminApi() {
        String alertPayload = """
            {
              "receiver": "call-center",
              "status": "firing",
              "alerts": [
                {
                  "status": "firing",
                  "labels": {
                    "alertname": "DatabaseDown",
                    "team": "payments"
                  },
                  "annotations": {
                    "description": "Database unreachable"
                  },
                  "startsAt": "2026-01-01T00:00:00Z",
                  "endsAt": "0001-01-01T00:00:00Z",
                  "fingerprint": "fp-DatabaseDown-payments"
                }
              ]
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .header("X-Grafana-Webhook-Secret", WEBHOOK_SECRET)
            .body(alertPayload)
        .when()
            .post("/webhook/grafana")
        .then()
            .statusCode(200);

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get("/admin/incidents")
        .then()
            .statusCode(200)
            .body("totalElements", greaterThanOrEqualTo(1))
            .body("content[0]", notNullValue())
            .body("content[0].alertName", notNullValue());
    }
}
