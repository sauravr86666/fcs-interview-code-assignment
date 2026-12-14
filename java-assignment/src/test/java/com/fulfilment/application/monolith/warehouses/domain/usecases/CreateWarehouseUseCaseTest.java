package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;
import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

class CreateWarehouseUseCaseTest {
  @Test void createsValidWarehouseWithTimestamp() {
    var store = new FakeWarehouseStore();
    var warehouse = warehouse("BU-1", "ZWOLLE-001", 40, 10);
    new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse);
    assertEquals(1, store.rows.size());
    assertNotNull(warehouse.createdAt);
    assertNull(warehouse.archivedAt);
  }

  @Test void rejectsDuplicateUnknownAndInvalidCapacity() {
    var store = new FakeWarehouseStore();
    var existing = warehouse("BU-1", "ZWOLLE-001", 10, 1);
    store.create(existing);
    assertEquals(409, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse("BU-1", "ZWOLLE-001", 10, 1))).getResponse().getStatus());
    assertEquals(400, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse("BU-2", "UNKNOWN", 10, 1))).getResponse().getStatus());
    assertEquals(400, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse("BU-3", "ZWOLLE-001", 10, 11))).getResponse().getStatus());
    assertEquals(400, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(null)).getResponse().getStatus());
    assertEquals(400, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse(" ", "ZWOLLE-001", 10, 1))).getResponse().getStatus());
  }

  @Test void enforcesLocationCountAndAggregateCapacity() {
    var store = new FakeWarehouseStore();
    store.activeCount = 1;
    assertEquals(409, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse("BU-2", "ZWOLLE-001", 10, 1))).getResponse().getStatus());
    store.activeCount = 0;
    store.activeCapacity = 35;
    assertEquals(409, assertThrows(WebApplicationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(warehouse("BU-2", "ZWOLLE-001", 10, 1))).getResponse().getStatus());
  }

  private static Warehouse warehouse(String code, String location, int capacity, int stock) {
    var w = new Warehouse(); w.businessUnitCode = code; w.location = location; w.capacity = capacity; w.stock = stock; return w;
  }
}
