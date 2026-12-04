package com.qa.suite.tests.api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/** Contract tests: validate response structure and types against JSON Schema files. */
@Epic("API Tests")
@Feature("Contract (JSON schema)")
public class SchemaApiTest extends BaseApiTest {

    @Story("Response structure")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "GET /posts/1 matches the post JSON schema")
    public void singlePost_matchesSchema() {
        given().spec(requestSpec)
                .when().get("/posts/1")
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Story("Response structure")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "GET /posts matches the posts-list JSON schema")
    public void postsList_matchesSchema() {
        given().spec(requestSpec)
                .when().get("/posts")
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/posts-list-schema.json"));
    }

    @Story("Response structure")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "GET /users/1 matches the user JSON schema")
    public void singleUser_matchesSchema() {
        given().spec(requestSpec)
                .when().get("/users/1")
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Story("Response structure")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "api", description = "POST /posts response matches the post JSON schema")
    public void createdPost_matchesSchema() {
        Map<String, Object> payload = Map.of("title", "schema check", "body", "body text", "userId", 2);

        given().spec(requestSpec).body(payload)
                .when().post("/posts")
                .then().statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }
}