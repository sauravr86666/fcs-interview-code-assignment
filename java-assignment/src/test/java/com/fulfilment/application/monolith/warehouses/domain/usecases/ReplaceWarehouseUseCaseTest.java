package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;
import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

class ReplaceWarehouseUseCaseTest {
  @Test void archivesPreviousVersionAndCreatesReplacement() {
    var store = new FakeWarehouseStore(); var old = warehouse("BU-1", "ZWOLLE-001", 20, 5); store.create(old);
    var replacement = warehouse("BU-1", "ZWOLLE-002", 30, 5);
    new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement);
    assertNotNull(old.archivedAt); assertNotNull(replacement.createdAt); assertEquals(2, store.rows.size());
  }
  @Test void rejectsMissingWarehouseAndIncompatibleStock() {
    var store = new FakeWarehouseStore(); var replacement = warehouse("BU-1", "ZWOLLE-001", 20, 5);
    assertEquals(404, assertThrows(WebApplicationException.class, () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement)).getResponse().getStatus());
    var old = warehouse("BU-1", "ZWOLLE-001", 20, 5); store.create(old);
    replacement.stock = 4;
    assertEquals(400, assertThrows(WebApplicationException.class, () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement)).getResponse().getStatus());
    replacement.stock = 5; replacement.capacity = 4;
    assertEquals(400, assertThrows(WebApplicationException.class, () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement)).getResponse().getStatus());
  }
  @Test void rejectsUnknownLocationAndEnforcesTargetLocationLimits() {
    var store = new FakeWarehouseStore();
    store.create(warehouse("BU-1", "AMSTERDAM-001", 20, 5));
    var missingLocation = warehouse("BU-1", "UNKNOWN", 20, 5);
    assertEquals(400, assertThrows(WebApplicationException.class,
        () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(missingLocation)).getResponse().getStatus());
    var limited = warehouse("BU-1", "ZWOLLE-001", 20, 5);
    store.activeCount = 1;
    assertEquals(409, assertThrows(WebApplicationException.class,
        () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(limited)).getResponse().getStatus());
    store.activeCount = 0; store.activeCapacity = 25;
    assertEquals(409, assertThrows(WebApplicationException.class,
        () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(limited)).getResponse().getStatus());
  }
  private static Warehouse warehouse(String code, String location, int capacity, int stock) {
    var w = new Warehouse(); w.businessUnitCode = code; w.location = location; w.capacity = capacity; w.stock = stock; return w;
  }
}
