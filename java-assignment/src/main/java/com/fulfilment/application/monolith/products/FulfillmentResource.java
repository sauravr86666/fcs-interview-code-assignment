package com.fulfilment.application.monolith.products;

import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.inject.Inject;
import com.fulfilment.application.monolith.products.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.WebApplicationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Path("fulfillment")
@ApplicationScoped
public class FulfillmentResource {
  @Inject ProductRepository productRepository;
  @Inject StoreRepository storeRepository;
  @Inject WarehouseLookup warehouseLookup;
  @PUT
  @Path("stores/{storeId}/products/{productId}/warehouses")
  @Transactional
  public void assign(@PathParam("storeId") Long storeId, @PathParam("productId") Long productId,
      List<Long> warehouseIds) {
    Store store = storeRepository.findById(storeId);
    Product product = productRepository.findById(productId);
    if (store == null || product == null) throw new WebApplicationException("Store or product not found.", 404);
    if (warehouseIds == null || warehouseIds.isEmpty() || new HashSet<>(warehouseIds).size() != warehouseIds.size())
      throw new WebApplicationException("Provide a non-empty list of unique warehouse IDs.", 400);
    if (warehouseIds.size() > 2) throw new WebApplicationException("A product can use at most two warehouses per store.", 400);
    Set<DbWarehouse> warehouses = new HashSet<>();
    for (Long id : warehouseIds) {
      DbWarehouse warehouse = warehouseLookup.findById(id);
      if (warehouse == null || warehouse.archivedAt != null) throw new WebApplicationException("Active warehouse not found: " + id, 404);
      warehouses.add(warehouse);
    }
    Set<DbWarehouse> additionalForStore = new HashSet<>(warehouses);
    additionalForStore.removeAll(store.fulfillmentWarehouses);
    if (store.fulfillmentWarehouses.size() + additionalForStore.size() > 3)
      throw new WebApplicationException("A store can use at most three warehouses.", 400);
    for (DbWarehouse warehouse : warehouses) {
      long distinctProducts = productRepository.getEntityManager()
          .createQuery("select count(distinct p.id) from Product p join p.fulfillmentWarehouses w where w = :warehouse", Long.class)
          .setParameter("warehouse", warehouse).getSingleResult();
      boolean alreadyAssigned = product.fulfillmentWarehouses.contains(warehouse);
      if (!alreadyAssigned && distinctProducts >= 5)
        throw new WebApplicationException("A warehouse can store at most five product types.", 400);
    }
    product.fulfillmentStores.add(store);
    product.fulfillmentWarehouses.addAll(warehouses);
    store.fulfillmentWarehouses.addAll(warehouses);
  }

  @ApplicationScoped
  public static class StoreRepository implements PanacheRepository<Store> {}

  @ApplicationScoped
  public static class WarehouseLookup implements PanacheRepository<DbWarehouse> {}
}
