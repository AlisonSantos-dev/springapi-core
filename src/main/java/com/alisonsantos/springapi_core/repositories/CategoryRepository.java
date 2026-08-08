package com.alisonsantos.springapi_core.repositories;

import com.alisonsantos.springapi_core.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
