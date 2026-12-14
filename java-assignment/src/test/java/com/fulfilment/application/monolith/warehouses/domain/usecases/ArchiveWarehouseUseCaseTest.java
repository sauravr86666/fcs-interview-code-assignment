package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

class ArchiveWarehouseUseCaseTest {
  @Test void archivesExistingWarehouse() {
    var store = new FakeWarehouseStore(); var warehouse = new Warehouse(); warehouse.businessUnitCode = "BU-1"; store.create(warehouse);
    new ArchiveWarehouseUseCase(store).archive(warehouse);
    assertNotNull(warehouse.archivedAt);
  }
  @Test void rejectsMissingWarehouse() {
    var missing = new Warehouse(); missing.businessUnitCode = "MISSING";
    assertEquals(404, assertThrows(WebApplicationException.class, () -> new ArchiveWarehouseUseCase(new FakeWarehouseStore()).archive(missing)).getResponse().getStatus());
  }
}
