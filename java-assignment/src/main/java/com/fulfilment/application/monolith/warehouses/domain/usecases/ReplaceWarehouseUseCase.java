package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    Warehouse oldWarehouse = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (oldWarehouse == null) throw new WebApplicationException("Warehouse not found.", 404);
    if (newWarehouse.capacity == null || newWarehouse.stock == null || newWarehouse.capacity < oldWarehouse.stock
        || !oldWarehouse.stock.equals(newWarehouse.stock))
      throw new WebApplicationException("Replacement capacity must accommodate and match existing stock.", 400);
    var location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null || newWarehouse.capacity > location.maxCapacity)
      throw new WebApplicationException("Unknown location or capacity exceeds location limit.", 400);
    if (!oldWarehouse.location.equals(newWarehouse.location) &&
        (warehouseStore.countActiveAtLocation(newWarehouse.location) >= location.maxNumberOfWarehouses ||
         warehouseStore.sumActiveCapacityAtLocation(newWarehouse.location) + newWarehouse.capacity > location.maxCapacity))
      throw new WebApplicationException("Warehouse capacity or count limit reached for location.", 409);
    oldWarehouse.archivedAt = LocalDateTime.now();
    warehouseStore.update(oldWarehouse);
    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
  }
}
