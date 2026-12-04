package com.qa.suite.tests.api;

import com.qa.suite.db.DbUtil;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Pattern: the DB holds the expected source of truth; the API response is validated against it.
 * In a real project the DB would be the app's own database, queried after/before an API call.
 */
@Epic("API Tests")
@Feature("API vs DB consistency")
public class ApiVsDbTest extends BaseApiTest {

    @DataProvider(name = "expectedUsers")
    public Object[][] expectedUsers() {
        List<Map<String, Object>> rows = DbUtil.query("SELECT id, username, email FROM expected_users ORDER BY id");
        return rows.stream()
                .map(r -> new Object[]{r.get("id"), r.get("username"), r.get("email")})
                .toArray(Object[][]::new);
    }

    @Story("API data matches database records")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"api", "db"}, dataProvider = "expectedUsers", description = "API user matches DB record")
    public void apiUserMatchesDbRecord(int id, String username, String email) {
        Allure.getLifecycle().updateTestCase(t ->
                t.setName("GET /users/" + id + " matches the DB record for '" + username + "'"));

        given().spec(requestSpec)
                .when().get("/users/{id}", id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("username", equalTo(username))
                .body("email", equalTo(email));
    }
}