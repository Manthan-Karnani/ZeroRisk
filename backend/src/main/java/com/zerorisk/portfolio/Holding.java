package com.zerorisk.portfolio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/** One row of the "holdings" table: a stock that a user owns. A user has at most one row per stock. */
@Entity
@Table(name = "holdings", uniqueConstraints = @UniqueConstraint(name = "uk_holdings_user_symbol", columnNames = {"user_id", "symbol"}))
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Which user owns the stock (users.id). */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false)
    private int quantity;

    /** Price the user paid for one share, in INR. */
    @Column(name = "buy_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal buyPrice;

    protected Holding() {
        // for JPA
    }

    public Holding(Long userId, String symbol, int quantity, BigDecimal buyPrice) {
        this.userId = userId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.buyPrice = buyPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }
}
