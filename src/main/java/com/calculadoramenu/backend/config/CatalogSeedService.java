package com.calculadoramenu.backend.config;

import com.calculadoramenu.backend.entity.CatalogItemEntity;
import com.calculadoramenu.backend.repository.CatalogRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CatalogSeedService implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(CatalogSeedService.class);

  private final CatalogRepository catalogRepository;
  private final ObjectMapper objectMapper;

  @Value("${app.catalog.seed-file:../calculadora-menu/src/data/db.ts}")
  private String seedFilePath;

  public CatalogSeedService(CatalogRepository catalogRepository, ObjectMapper objectMapper) {
    this.catalogRepository = catalogRepository;
    this.objectMapper = objectMapper;
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    long existingCatalogItems = catalogRepository.count();
    if (existingCatalogItems > 0) {
      log.info("Seed de catalogo omitido: ya existen {} registros en BD", existingCatalogItems);
      return;
    }

    Path resolvedSeedPath = resolveSeedPath(seedFilePath);
    log.info("Sembrando catalogo desde {} (user.dir={})", resolvedSeedPath,
        System.getProperty("user.dir"));

    List<CatalogSeedItem> catalogItems = readItemsFromTsFile(resolvedSeedPath);
    List<CatalogItemEntity> entities = catalogItems.stream().map(item -> {
      CatalogItemEntity entity = new CatalogItemEntity();
      entity.setId(item.id());
      entity.setName(item.name());
      entity.setPrice(item.price());
      return entity;
    }).toList();

    catalogRepository.saveAll(entities);
    log.info("Seed de catalogo completado: {} registros insertados", entities.size());
  }

  private List<CatalogSeedItem> readItemsFromTsFile(Path filePath) throws IOException {
    if (!Files.exists(filePath)) {
      throw new IllegalStateException("No existe el archivo de seed: " + filePath.toAbsolutePath());
    }

    String content = Files.readString(filePath, StandardCharsets.UTF_8);
    int equalsIndex = content.indexOf('=');
    int arrayStart = equalsIndex >= 0 ? content.indexOf('[', equalsIndex) : content.indexOf('[');
    int arrayEnd = content.lastIndexOf(']');

    if (arrayStart < 0 || arrayEnd <= arrayStart) {
      throw new IllegalStateException("No se encontro el arreglo de catalogo en db.ts");
    }

    String jsonArray = content.substring(arrayStart, arrayEnd + 1);
    return objectMapper
        .readerFor(new TypeReference<List<CatalogSeedItem>>() {
        })
        .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
        .readValue(jsonArray);
  }

  private Path resolveSeedPath(String configuredPath) {
    Path rawPath = Path.of(configuredPath).normalize();
    if (rawPath.isAbsolute()) {
      return rawPath;
    }

    Path userDir = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
    Path fromUserDir = userDir.resolve(rawPath).normalize();
    if (Files.exists(fromUserDir)) {
      return fromUserDir;
    }

    Path parent = userDir.getParent();
    if (parent != null) {
      Path fromParent = parent.resolve(rawPath).normalize();
      if (Files.exists(fromParent)) {
        return fromParent;
      }
    }

    return fromUserDir;
  }

  private record CatalogSeedItem(Integer id, String name, BigDecimal price) {
  }
}

