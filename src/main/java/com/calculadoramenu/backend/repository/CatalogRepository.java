package com.calculadoramenu.backend.repository;

import com.calculadoramenu.backend.entity.CatalogItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CatalogRepository extends JpaRepository<CatalogItemEntity, Integer> {
}

