package com.alisonsantos.springapi_core.repositories;

import com.alisonsantos.springapi_core.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
