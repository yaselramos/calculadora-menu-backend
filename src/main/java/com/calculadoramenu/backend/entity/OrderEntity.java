package com.calculadoramenu.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class OrderEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal subtotal;

  @Column(name = "tip_percent", nullable = false)
  private Integer tipPercent;

  @Column(name = "tip_amount", nullable = false, precision = 12, scale = 2)
  private BigDecimal tipAmount;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal total;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderLineEntity> items = new ArrayList<>();

  public void addItem(OrderLineEntity item) {
    items.add(item);
    item.setOrder(this);
  }

  public Long getId() {
    return id;
  }

  public BigDecimal getSubtotal() {
    return subtotal;
  }

  public void setSubtotal(BigDecimal subtotal) {
    this.subtotal = subtotal;
  }

  public Integer getTipPercent() {
    return tipPercent;
  }

  public void setTipPercent(Integer tipPercent) {
    this.tipPercent = tipPercent;
  }

  public BigDecimal getTipAmount() {
    return tipAmount;
  }

  public void setTipAmount(BigDecimal tipAmount) {
    this.tipAmount = tipAmount;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public void setTotal(BigDecimal total) {
    this.total = total;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(OffsetDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public List<OrderLineEntity> getItems() {
    return items;
  }
}

