package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseEndpointIT {
  @Test void listReturnsSeededActiveWarehouses() {
    given().when().get("/warehouse").then().statusCode(200)
        .body("businessUnitCode", hasItems("MWH.001", "MWH.012", "MWH.023"));
  }

  @Test void archivesWarehouseAndRemovesItFromActiveList() {
    given().when().delete("/warehouse/MWH.001").then().statusCode(204);
    given().when().get("/warehouse").then().statusCode(200).body("businessUnitCode", not(hasItem("MWH.001")));
  }
}
