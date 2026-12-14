package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ProductEndpointTest {
  @Test void listsSeededProducts() {
    given().when().get("/product").then().statusCode(200).body("size()", greaterThan(0));
  }
}
