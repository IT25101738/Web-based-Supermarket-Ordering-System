package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductInventoryRepository extends JpaRepository<ProductInventory, Long> {
    List<ProductInventory> findByStockQtyLessThanEqualAndStatus(int threshold, String status);
    List<ProductInventory> findByStatus(String status);
}
