package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.FavoriteItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface FavoriteItemRepository extends JpaRepository<FavoriteItem, Long> {

    List<FavoriteItem> findByCustomerEmailOrderByAddedAtDesc(String customerEmail);

    boolean existsByCustomerEmailAndProductId(String customerEmail, Long productId);

    @Transactional
    void deleteByCustomerEmailAndProductId(String customerEmail, Long productId);
}
