package com.adventureworks.orders.repository;

import com.adventureworks.orders.model.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Integer> {
    List<SalesOrder> findByCustomerId(Integer customerId);
}