package dk.sgc.callcenter.bootstrap.admin;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class TeamAdminResourceTest {

    private static final String ADMIN_KEY = "test-admin-key";
    private static final String TEAMS_URL = "/admin/teams";

    @Test
    void listTeamsReturns200WithSeededTeam() {
        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL)
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("[0].name", equalTo("payments"));
    }

    @Test
    void createTeamReturns201WithCreatedTeam() {
        String requestBody = """
            {
              "name": "infra",
              "displayName": "Infrastructure Team",
              "callCapPerHour": 3
            }
            """;

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body(requestBody)
        .when()
            .post(TEAMS_URL)
        .then()
            .statusCode(201)
            .body("name", equalTo("infra"))
            .body("displayName", equalTo("Infrastructure Team"))
            .body("id", notNullValue());
    }

    @Test
    void getTeamByIdReturns200() {
        // First create the team, then retrieve it
        String requestBody = """
            {
              "name": "security",
              "displayName": "Security Team",
              "callCapPerHour": 2
            }
            """;

        String teamId = given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body(requestBody)
        .when()
            .post(TEAMS_URL)
        .then()
            .statusCode(201)
            .extract().path("id");

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL + "/" + teamId)
        .then()
            .statusCode(200)
            .body("name", equalTo("security"));
    }

    @Test
    void deleteTeamReturns204() {
        String requestBody = """
            {
              "name": "temp-team",
              "displayName": "Temporary Team",
              "callCapPerHour": 1
            }
            """;

        String teamId = given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body(requestBody)
        .when()
            .post(TEAMS_URL)
        .then()
            .statusCode(201)
            .extract().path("id");

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .delete(TEAMS_URL + "/" + teamId)
        .then()
            .statusCode(204);
    }

    @Test
    void updateTeamReturns200() {
        String teamId = given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL)
        .then()
            .statusCode(200)
            .extract().path("[0].id");

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body("""
                {"displayName": "Payments Squad", "callCapPerHour": 10}
                """)
        .when()
            .put(TEAMS_URL + "/" + teamId)
        .then()
            .statusCode(200)
            .body("displayName", equalTo("Payments Squad"))
            .body("callCapPerHour", equalTo(10));
    }

    @Test
    void listMembersReturnsSeededMember() {
        String teamId = given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL)
        .then()
            .statusCode(200)
            .extract().path("[0].id");

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL + "/" + teamId + "/members")
        .then()
            .statusCode(200)
            .body("$", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    void addMemberReturns201ThenMemberAppearsInList() {
        String teamId = given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL)
        .then()
            .statusCode(200)
            .extract().path("[0].id");

        String memberId = given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body("""
                {"name": "Bob", "phone": "+4599887766", "role": "DEVELOPER"}
                """)
        .when()
            .post(TEAMS_URL + "/" + teamId + "/members")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("Bob"))
            .extract().path("id");

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL + "/" + teamId + "/members")
        .then()
            .statusCode(200)
            .body("id", org.hamcrest.Matchers.hasItem(memberId));
    }

    @Test
    void removeMemberReturns204() {
        String teamId = given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL)
        .then()
            .statusCode(200)
            .extract().path("[0].id");

        String memberId = given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ADMIN_KEY)
            .body("""
                {"name": "Temp Member", "phone": "+4511223344", "role": "DEVELOPER"}
                """)
        .when()
            .post(TEAMS_URL + "/" + teamId + "/members")
        .then()
            .statusCode(201)
            .extract().path("id");

        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .delete(TEAMS_URL + "/" + teamId + "/members/" + memberId)
        .then()
            .statusCode(204);
    }

    @Test
    void missingAuthorizationReturns401() {
        given()
        .when()
            .get(TEAMS_URL)
        .then()
            .statusCode(401);
    }

    @Test
    void getUnknownTeamReturns404() {
        given()
            .header("Authorization", "Bearer " + ADMIN_KEY)
        .when()
            .get(TEAMS_URL + "/00000000-0000-0000-0000-000000000000")
        .then()
            .statusCode(404);
    }
}
