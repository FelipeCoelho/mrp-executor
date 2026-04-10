package com.mrp.executor;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
class MrpExecutorResourceTest {

    @Test
    void testListJobs() {
        given()
            .when().get("/v1/jobs")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON);
    }

    @Test
    void testCreateJob() {
        String jobJson = """
                {
                    "name": "Test MRP Job",
                    "type": "PLANNING",
                    "priority": 1
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(jobJson)
            .when().post("/v1/jobs")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Test MRP Job"))
                .body("status", equalTo("PENDING"));
    }

    @Test
    void testCreateAndExecuteJob() {
        String jobJson = """
                {
                    "name": "Execute MRP Job",
                    "type": "EXECUTION",
                    "priority": 2
                }
                """;

        String id = given()
            .contentType(ContentType.JSON)
            .body(jobJson)
            .when().post("/v1/jobs")
            .then()
                .statusCode(201)
                .extract().path("id");

        given()
            .contentType(ContentType.JSON)
            .when().post("/v1/jobs/" + id + "/execute")
            .then()
                .statusCode(200)
                .body("status", equalTo("COMPLETED"))
                .body("result", notNullValue());
    }

    @Test
    void testGetStats() {
        given()
            .when().get("/v1/jobs/stats")
            .then()
                .statusCode(200)
                .body("total", notNullValue());
    }

    @Test
    void testJobNotFound() {
        given()
            .when().get("/v1/jobs/non-existent-id")
            .then()
                .statusCode(404);
    }

    @Test
    void testHealthCheck() {
        given()
            .when().get("/health")
            .then()
                .statusCode(200);
    }
}
