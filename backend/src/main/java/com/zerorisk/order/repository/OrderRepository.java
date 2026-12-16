package com.zerorisk.order.repository;

import com.zerorisk.order.entity.StockOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<StockOrder, Long> {
}
