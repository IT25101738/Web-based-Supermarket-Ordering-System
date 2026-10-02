package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.DiscountedProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DiscountedProductRepository extends JpaRepository<DiscountedProduct, Long> {
    List<DiscountedProduct> findByIsActiveTrue();
    List<DiscountedProduct> findAllByOrderByValidUntilAsc();

    // Find promotions that are currently valid: active AND within date range
    @Query("SELECT d FROM DiscountedProduct d WHERE d.isActive = true AND " +
           "(d.startDate IS NULL OR d.startDate <= :today) AND " +
           "(d.validUntil IS NULL OR d.validUntil >= :today)")
    List<DiscountedProduct> findCurrentlyActive(@Param("today") LocalDate today);
}
