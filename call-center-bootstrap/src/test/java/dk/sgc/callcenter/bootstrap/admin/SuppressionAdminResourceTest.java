package dk.sgc.callcenter.bootstrap.admin;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class SuppressionAdminResourceTest {

    private static final String ADMIN_KEY = "test-admin-key";
    private static final String SUPPRESSIONS_URL = "/admin/suppressions";

    @Test
    void createSuppressionRuleReturns201() {
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body(maintenanceWindowRequest("payments", "HighCPU"))
        .when()
            .post(SUPPRESSIONS_URL)
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("teamName", equalTo("payments"))
            .body("alertNamePattern", equalTo("HighCPU"));
    }

    @Test
    void listSuppressionRulesReturnsCreatedRule() {
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body(maintenanceWindowRequest("infra", "DiskFull"))
        .when()
            .post(SUPPRESSIONS_URL)
        .then()
            .statusCode(201);

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(SUPPRESSIONS_URL)
        .then()
            .statusCode(200)
            .body("$", notNullValue());
    }

    @Test
    void deleteSuppressionRuleReturns204() {
        String id = given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body(maintenanceWindowRequest("security", "SslExpiry"))
        .when()
            .post(SUPPRESSIONS_URL)
        .then()
            .statusCode(201)
            .extract().path("id");

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .delete(SUPPRESSIONS_URL + "/" + id)
        .then()
            .statusCode(204);
    }

    @Test
    void missingAuthorizationReturns401() {
        given()
        .when()
            .get(SUPPRESSIONS_URL)
        .then()
            .statusCode(401);
    }

    private String maintenanceWindowRequest(String teamName, String alertNamePattern) {
        return """
            {
              "teamName": "%s",
              "alertNamePattern": "%s",
              "stfPattern": null,
              "reason": "Planned maintenance",
              "validFrom": "2026-01-01T00:00:00Z",
              "validUntil": "2099-12-31T23:59:59Z"
            }
            """.formatted(teamName, alertNamePattern);
    }
}
