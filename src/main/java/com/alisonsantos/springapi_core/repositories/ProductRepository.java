package com.alisonsantos.springapi_core.repositories;

import com.alisonsantos.springapi_core.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
