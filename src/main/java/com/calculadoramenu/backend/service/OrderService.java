package com.calculadoramenu.backend.service;

import com.calculadoramenu.backend.entity.CatalogItemEntity;
import com.calculadoramenu.backend.repository.CatalogRepository;
import com.calculadoramenu.backend.entity.OrderEntity;
import com.calculadoramenu.backend.entity.OrderLineEntity;
import com.calculadoramenu.backend.dto.CreateOrderItemRequest;
import com.calculadoramenu.backend.dto.CreateOrderRequest;
import com.calculadoramenu.backend.dto.CreateOrderResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

import com.calculadoramenu.backend.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final CatalogRepository catalogRepository;

  public OrderService(OrderRepository orderRepository, CatalogRepository catalogRepository) {
    this.orderRepository = orderRepository;
    this.catalogRepository = catalogRepository;
  }

  @Transactional
  public CreateOrderResponse createOrder(CreateOrderRequest request) {
    OrderEntity order = new OrderEntity();
    order.setCreatedAt(OffsetDateTime.now());
    order.setTipPercent(request.tipPercent());

    BigDecimal subtotal = BigDecimal.ZERO;

    for (CreateOrderItemRequest itemRequest : request.items()) {
      CatalogItemEntity catalogItem = catalogRepository.findById(itemRequest.productId())
          .orElseThrow(() -> new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Producto no encontrado: " + itemRequest.productId()));

      int quantity = itemRequest.quantity();
      if (quantity <= 0) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
      }

      BigDecimal lineTotal = catalogItem.getPrice().multiply(BigDecimal.valueOf(quantity));
      subtotal = subtotal.add(lineTotal);

      OrderLineEntity line = new OrderLineEntity();
      line.setProductId(catalogItem.getId());
      line.setName(catalogItem.getName());
      line.setUnitPrice(catalogItem.getPrice());
      line.setQuantity(quantity);
      line.setLineTotal(lineTotal);

      order.addItem(line);
    }

    BigDecimal tipAmount = subtotal
        .multiply(BigDecimal.valueOf(request.tipPercent()))
        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    BigDecimal total = subtotal.add(tipAmount);

    order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
    order.setTipAmount(tipAmount);
    order.setTotal(total.setScale(2, RoundingMode.HALF_UP));

    OrderEntity savedOrder = orderRepository.save(order);
    return new CreateOrderResponse(savedOrder.getId(), "SAVED", savedOrder.getCreatedAt());
  }
}

