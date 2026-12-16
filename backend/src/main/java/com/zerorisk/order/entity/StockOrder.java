package com.zerorisk.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

/** One row of the "orders" table: one purchase or one sale. Rows are only added, never changed, so this is the user's history. */
@Entity
@Table(name = "orders")
public class StockOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Who bought or sold (users.id). */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** BUY or SELL. The default marks orders saved before this column existed as BUY. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @ColumnDefault("'BUY'")
    private OrderType type;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false)
    private int quantity;

    /** Price of one share at the time of the order, in INR. */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected StockOrder() {
        // for JPA
    }

    public StockOrder(Long userId, OrderType type, String symbol, int quantity, BigDecimal price) {
        this.userId = userId;
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getUserId() {
        return userId;
    }

    public OrderType getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
