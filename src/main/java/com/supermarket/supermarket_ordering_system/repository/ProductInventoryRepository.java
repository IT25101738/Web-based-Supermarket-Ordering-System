package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductInventoryRepository extends JpaRepository<ProductInventory, Long> {
    // Retrieves products that are at or below a specific stock threshold and match a given status (e.g., for low-stock alerts).
    List<ProductInventory> findByStockQtyLessThanEqualAndStatus(int threshold, String status);

    // Retrieves all products that match the specified status.
    List<ProductInventory> findByStatus(String status);
}
