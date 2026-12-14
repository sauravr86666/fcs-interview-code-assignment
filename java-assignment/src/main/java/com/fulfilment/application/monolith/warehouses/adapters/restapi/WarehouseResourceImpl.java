package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;
import com.fulfilment.application.monolith.warehouses.domain.usecases.CreateWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ReplaceWarehouseUseCase;
import com.fulfilment.application.monolith.warehouses.domain.usecases.ArchiveWarehouseUseCase;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject private WarehouseRepository warehouseRepository;
  @Inject private CreateWarehouseUseCase createWarehouse;
  @Inject private ReplaceWarehouseUseCase replaceWarehouse;
  @Inject private ArchiveWarehouseUseCase archiveWarehouse;

  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAllActive().stream().map(this::toWarehouseResponse).toList();
  }

  @Override
  @Transactional
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    var model = toModel(data);
    createWarehouse.create(model);
    return toWarehouseResponse(model);
  }

  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    var entity = warehouseRepository.findActiveEntity(id);
    if (entity == null) throw new WebApplicationException("Warehouse not found.", 404);
    return toWarehouseResponse(entity.toWarehouse());
  }

  @Override
  @Transactional
  public void archiveAWarehouseUnitByID(String id) {
    var entity = warehouseRepository.findActiveEntity(id);
    if (entity == null) throw new WebApplicationException("Warehouse not found.", 404);
    archiveWarehouse.archive(entity.toWarehouse());
  }

  @Override
  @Transactional
  public Warehouse replaceTheCurrentActiveWarehouse(
      String businessUnitCode, @NotNull Warehouse data) {
    var model = toModel(data);
    model.businessUnitCode = businessUnitCode;
    replaceWarehouse.replace(model);
    return toWarehouseResponse(model);
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toModel(com.warehouse.api.beans.Warehouse data) {
    var model = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    model.businessUnitCode = data.getBusinessUnitCode();
    model.location = data.getLocation();
    model.capacity = data.getCapacity();
    model.stock = data.getStock();
    model.createdAt = LocalDateTime.now();
    return model;
  }

  private Warehouse toWarehouseResponse(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    var response = new Warehouse();
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }
}
