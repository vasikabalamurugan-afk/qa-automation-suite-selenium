package com.qa.suite.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("API Tests")
@Feature("Posts API")
public class PostsApiTest extends BaseApiTest {

    @Story("Read posts")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "api", description = "GET /posts/1 returns the expected post")
    public void getPostById_returnsExpectedShape() {
        given().spec(requestSpec)
                .when().get("/posts/1")
                .then().statusCode(200)
                .spec(fastJsonSpec)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()));
    }

    @Story("Read posts")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "GET /posts returns all 100 posts")
    public void getAllPosts_returns100() {
        given().spec(requestSpec)
                .when().get("/posts")
                .then().statusCode(200)
                .body("size()", equalTo(100))
                .body("userId", everyItem(allOf(greaterThanOrEqualTo(1), lessThanOrEqualTo(10))));
    }

    @Story("Read posts")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "GET /posts?userId=3 returns only that user's posts")
    public void filterPostsByUser_returnsOnlyThatUser() {
        given().spec(requestSpec).queryParam("userId", 3)
                .when().get("/posts")
                .then().statusCode(200)
                .body("size()", greaterThan(0))
                .body("userId", everyItem(equalTo(3)));
    }

    @Story("Create post")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "api", description = "POST /posts creates a post and echoes the payload (201)")
    public void createPost_returns201AndEchoesPayload() {
        Map<String, Object> payload = Map.of("title", "qa title", "body", "qa body", "userId", 7);

        given().spec(requestSpec).body(payload)
                .when().post("/posts")
                .then().statusCode(201)
                .body("title", equalTo("qa title"))
                .body("body", equalTo("qa body"))
                .body("userId", equalTo(7))
                .body("id", notNullValue());
    }

    @Story("Update post")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "PUT /posts/1 updates the post (200)")
    public void updatePost_returns200() {
        Map<String, Object> payload = Map.of("id", 1, "title", "updated", "body", "updated body", "userId", 1);

        given().spec(requestSpec).body(payload)
                .when().put("/posts/1")
                .then().statusCode(200)
                .body("title", equalTo("updated"));
    }

    @Story("Delete post")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "DELETE /posts/1 succeeds (200)")
    public void deletePost_returns200() {
        given().spec(requestSpec)
                .when().delete("/posts/1")
                .then().statusCode(200);
    }

    @Story("Error handling")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "GET /posts/99999 returns 404 for an unknown post")
    public void getUnknownPost_returns404() {
        given().spec(requestSpec)
                .when().get("/posts/99999")
                .then().statusCode(404);
    }
}