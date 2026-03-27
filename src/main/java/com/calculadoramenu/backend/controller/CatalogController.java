package com.calculadoramenu.backend.controller;

import java.math.BigDecimal;
import java.util.List;

import com.calculadoramenu.backend.repository.CatalogRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

  private final CatalogRepository catalogRepository;

  public CatalogController(CatalogRepository catalogRepository) {
    this.catalogRepository = catalogRepository;
  }

  @GetMapping
  public List<CatalogItemResponse> getCatalog() {
    return catalogRepository.findAll().stream()
        .sorted((a, b) -> Integer.compare(a.getId(), b.getId()))
        .map(item -> new CatalogItemResponse(item.getId(), item.getName(), item.getPrice()))
        .toList();
  }

  public record CatalogItemResponse(Integer id, String name, BigDecimal price) {
  }
}

