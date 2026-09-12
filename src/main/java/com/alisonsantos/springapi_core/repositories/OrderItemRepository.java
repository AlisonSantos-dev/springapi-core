package com.alisonsantos.springapi_core.repositories;

import com.alisonsantos.springapi_core.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
