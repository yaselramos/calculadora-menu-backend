package com.calculadoramenu.backend.repository;

import com.calculadoramenu.backend.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
}

