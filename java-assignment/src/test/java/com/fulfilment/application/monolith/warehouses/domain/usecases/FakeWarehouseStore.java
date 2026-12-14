package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;

class FakeWarehouseStore implements WarehouseStore {
  final List<Warehouse> rows = new ArrayList<>();
  long activeCount;
  long activeCapacity;
  @Override public List<Warehouse> getAll() { return new ArrayList<>(rows); }
  @Override public void create(Warehouse warehouse) { rows.add(warehouse); }
  @Override public void update(Warehouse warehouse) {}
  @Override public void remove(Warehouse warehouse) {}
  @Override public Warehouse findByBusinessUnitCode(String code) {
    return rows.stream().filter(w -> code.equals(w.businessUnitCode) && w.archivedAt == null).findFirst().orElse(null);
  }
  @Override public long countActiveAtLocation(String location) { return activeCount; }
  @Override public long sumActiveCapacityAtLocation(String location) { return activeCapacity; }
}
