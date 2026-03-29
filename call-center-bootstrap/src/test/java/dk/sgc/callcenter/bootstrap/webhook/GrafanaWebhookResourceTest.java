package dk.sgc.callcenter.bootstrap.webhook;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class GrafanaWebhookResourceTest {

    private static final String VALID_SECRET = "test-secret";
    private static final String WEBHOOK_URL = "/webhook/grafana";

    @Test
    void validFiringAlertReturns200() {
        String payload = firingAlertPayload("HighCPU", "payments");

        given()
            .contentType(ContentType.JSON)
            .header("X-Grafana-Webhook-Secret", VALID_SECRET)
            .body(payload)
        .when()
            .post(WEBHOOK_URL)
        .then()
            .statusCode(200);
    }

    @Test
    void missingSecretHeaderReturns401() {
        String payload = firingAlertPayload("HighCPU", "payments");

        given()
            .contentType(ContentType.JSON)
            .body(payload)
        .when()
            .post(WEBHOOK_URL)
        .then()
            .statusCode(401);
    }

    @Test
    void wrongSecretReturns401() {
        String payload = firingAlertPayload("HighCPU", "payments");

        given()
            .contentType(ContentType.JSON)
            .header("X-Grafana-Webhook-Secret", "wrong-secret")
            .body(payload)
        .when()
            .post(WEBHOOK_URL)
        .then()
            .statusCode(401);
    }

    @Test
    void resolvedAlertReturns200() {
        String payload = resolvedAlertPayload("HighCPU", "payments");

        given()
            .contentType(ContentType.JSON)
            .header("X-Grafana-Webhook-Secret", VALID_SECRET)
            .body(payload)
        .when()
            .post(WEBHOOK_URL)
        .then()
            .statusCode(200);
    }

    private String firingAlertPayload(String alertName, String team) {
        return """
            {
              "receiver": "call-center",
              "status": "firing",
              "alerts": [
                {
                  "status": "firing",
                  "labels": {
                    "alertname": "%s",
                    "team": "%s"
                  },
                  "annotations": {
                    "description": "Test alert for %s"
                  },
                  "startsAt": "2026-01-01T00:00:00Z",
                  "endsAt": "0001-01-01T00:00:00Z",
                  "fingerprint": "fp-%s-%s"
                }
              ]
            }
            """.formatted(alertName, team, alertName, alertName, team);
    }

    private String resolvedAlertPayload(String alertName, String team) {
        return """
            {
              "receiver": "call-center",
              "status": "resolved",
              "alerts": [
                {
                  "status": "resolved",
                  "labels": {
                    "alertname": "%s",
                    "team": "%s"
                  },
                  "annotations": {},
                  "startsAt": "2026-01-01T00:00:00Z",
                  "endsAt": "2026-01-01T01:00:00Z",
                  "fingerprint": "fp-%s-%s"
                }
              ]
            }
            """.formatted(alertName, team, alertName, team);
    }
}
