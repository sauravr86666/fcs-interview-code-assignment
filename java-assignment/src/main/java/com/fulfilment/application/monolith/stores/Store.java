package com.fulfilment.application.monolith.stores;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import java.util.HashSet;
import java.util.Set;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;

@Entity
@Cacheable
public class Store extends PanacheEntity {

  @Column(length = 40, unique = true)
  public String name;

  public int quantityProductsInStock;

  @ManyToMany
  public Set<DbWarehouse> fulfillmentWarehouses = new HashSet<>();

  public Store() {}

  public Store(String name) {
    this.name = name;
  }
}
