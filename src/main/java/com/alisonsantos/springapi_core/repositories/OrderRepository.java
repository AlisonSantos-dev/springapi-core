package com.alisonsantos.springapi_core.repositories;

import com.alisonsantos.springapi_core.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
