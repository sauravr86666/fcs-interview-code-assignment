package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    persist(DbWarehouse.fromWarehouse(warehouse));
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse entity = find("businessUnitCode = ?1 and archivedAt is null", warehouse.businessUnitCode).firstResult();
    if (entity == null) throw new jakarta.ws.rs.NotFoundException("Active warehouse " + warehouse.businessUnitCode + " not found");
    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.createdAt = warehouse.createdAt;
    entity.archivedAt = warehouse.archivedAt;
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse entity = find("businessUnitCode = ?1 and archivedAt is null", warehouse.businessUnitCode).firstResult();
    if (entity != null) entity.archivedAt = warehouse.archivedAt;
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity = find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
    return entity == null ? null : entity.toWarehouse();
  }

  public DbWarehouse findActiveEntity(String buCode) {
    return find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
  }

  @Override public long countActiveAtLocation(String location) {
    return count("location = ?1 and archivedAt is null", location);
  }

  @Override public long sumActiveCapacityAtLocation(String location) {
    Object result = getEntityManager().createQuery("select coalesce(sum(w.capacity), 0) from DbWarehouse w where w.location = :location and w.archivedAt is null")
        .setParameter("location", location).getSingleResult();
    return ((Number) result).longValue();
  }

  public List<Warehouse> getAllActive() {
    return list("archivedAt is null").stream().map(DbWarehouse::toWarehouse).toList();
  }
}
