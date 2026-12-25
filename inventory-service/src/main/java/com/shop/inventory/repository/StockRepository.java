package com.shop.inventory.repository;

import com.shop.inventory.domain.Stock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Long> {

    // Rows are locked in product id order, so two orders never wait on each other in a circle (deadlock).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.productId in :ids order by s.productId")
    List<Stock> findAllForUpdate(@Param("ids") Collection<Long> ids);
}