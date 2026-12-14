package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.enterprise.context.ApplicationScoped;
import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    validate(warehouse);
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null)
      throw new WebApplicationException("Business unit code already exists.", 409);
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) throw new WebApplicationException("Unknown warehouse location.", 400);
    if (warehouse.capacity > location.maxCapacity || warehouse.stock > warehouse.capacity)
      throw new WebApplicationException("Capacity or stock exceeds allowed limits.", 400);
    if (warehouseStore.countActiveAtLocation(warehouse.location) >= location.maxNumberOfWarehouses ||
          warehouseStore.sumActiveCapacityAtLocation(warehouse.location) + warehouse.capacity > location.maxCapacity)
        throw new WebApplicationException("Warehouse capacity or count limit reached for location.", 409);
    warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;
    warehouseStore.create(warehouse);
  }

  private void validate(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null || warehouse.businessUnitCode.isBlank()
        || warehouse.location == null || warehouse.location.isBlank() || warehouse.capacity == null
        || warehouse.stock == null || warehouse.capacity < 0 || warehouse.stock < 0)
      throw new WebApplicationException("Required warehouse fields are missing or invalid.", 400);
  }
}
